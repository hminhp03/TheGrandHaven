package com.grandhaven.util;

import com.grandhaven.constant.IdDocumentType;
import com.grandhaven.dto.request.ResidenceDeclarationRequest;
import com.grandhaven.exception.BusinessException;

import java.time.LocalDate;
import java.time.Period;
import java.util.EnumSet;
import java.util.Set;

/**
 * Business rules of a residence declaration at check-in: which documents a guest may be declared with, and which
 * details each document needs. The system checks that what the receptionist records is complete and consistent; it does
 * not check that a document is genuine (that is the receptionist's job against the original).
 *
 * <ul>
 *   <li>Vietnamese national: CCCD or passport; a guest under 14 may use a birth certificate instead.</li>
 *   <li>Foreign national: passport only (a foreign child as well). Only the form NA17 details are asked: name, gender,
 *       birth date, nationality, passport number and the end of the temporary residence.</li>
 *   <li>Vietnamese national: also the home address (province and ward) and the reason for staying, as on the national
 *       residence portal; occupation, workplace, phone and ethnic group are optional.</li>
 * </ul>
 *
 * <p>Layer: Util
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06
 *
 * @author Phan Hải Minh
 */
public final class DeclarationRules {

    /** A guest younger than this may be declared with a birth certificate (no CCCD is issued before 14). */
    public static final int CHILD_UNDER_AGE = 14;
    /** A guest younger than this must stay with an adult guest in the same villa. */
    public static final int ADULT_FROM_AGE = 18;
    private static final int MAX_AGE_YEARS = 120;

    private DeclarationRules() {}

    /** Whole years between the birth date and {@code on}; never negative. */
    public static int ageOn(LocalDate dateOfBirth, LocalDate on) {
        return Math.max(0, Period.between(dateOfBirth, on).getYears());
    }

    public static boolean isChild(LocalDate dateOfBirth, LocalDate on) {
        return ageOn(dateOfBirth, on) < CHILD_UNDER_AGE;
    }

    public static boolean isAdult(LocalDate dateOfBirth, LocalDate on) {
        return ageOn(dateOfBirth, on) >= ADULT_FROM_AGE;
    }

    /** The documents this guest may be declared with. */
    public static Set<IdDocumentType> allowedTypes(String nationalityCode, boolean child) {
        if (!CountryCatalog.isVietnam(nationalityCode)) {
            return EnumSet.of(IdDocumentType.PASSPORT);
        }
        return child
                ? EnumSet.of(IdDocumentType.CCCD, IdDocumentType.PASSPORT, IdDocumentType.BIRTH_CERTIFICATE)
                : EnumSet.of(IdDocumentType.CCCD, IdDocumentType.PASSPORT);
    }

    /**
     * Checks a normalised request (trimmed, number in upper case) for the stay [checkIn, checkOut]; throws a
     * {@link BusinessException} (400) naming the first problem.
     */
    public static void validate(ResidenceDeclarationRequest r, LocalDate checkIn, LocalDate checkOut) {
        CountryCatalog.Country nationality = CountryCatalog.find(r.getNationalityCode());
        if (nationality == null) {
            throw invalid("Choose the guest's nationality from the list.");
        }
        LocalDate dob = r.getDateOfBirth();
        if (dob == null) {
            throw invalid("Enter the date of birth.");
        }
        if (dob.isAfter(LocalDate.now()) || dob.isBefore(LocalDate.now().minusYears(MAX_AGE_YEARS))) {
            throw invalid("Check the date of birth.");
        }
        if (r.getGender() == null) {
            throw invalid("Choose the gender.");
        }

        IdDocumentType type = r.getIdType();
        if (type == null) {
            throw invalid("Please choose the ID document type.");
        }
        boolean vietnamese = CountryCatalog.isVietnam(nationality.code());
        boolean child = isChild(dob, checkIn);
        if (!allowedTypes(nationality.code(), child).contains(type)) {
            if (!vietnamese) {
                throw invalid("Foreign nationals must be declared with a passport.");
            }
            if (type == IdDocumentType.BIRTH_CERTIFICATE) {
                throw invalid("A birth certificate is accepted only for a guest under " + CHILD_UNDER_AGE + ".");
            }
            throw invalid("This document type is not accepted for this guest.");
        }
        IdDocumentValidator.validate(type, r.getIdNumber());

        CountryCatalog.Country issuer = CountryCatalog.find(r.getIssuingCountryCode());
        if (issuer == null) {
            throw invalid("Choose the country that issued the document.");
        }
        if (type != IdDocumentType.PASSPORT && !CountryCatalog.isVietnam(issuer.code())) {
            throw invalid("A CCCD or a Vietnamese birth certificate is issued by Vietnam.");
        }

        LocalDate expiry = r.getDocumentExpiryDate();
        if (type == IdDocumentType.PASSPORT && expiry == null) {
            throw invalid("Enter the passport's expiry date.");
        }
        if (expiry != null && type != IdDocumentType.BIRTH_CERTIFICATE && expiry.isBefore(checkIn)) {
            throw invalid("The document has expired: it must be valid on the arrival date.");
        }

        if (vietnamese) {
            validateVietnamese(r);
        } else {
            // form NA17: the temporary residence granted at the border must cover the whole stay
            LocalDate until = r.getTemporaryResidenceUntil();
            if (until == null) {
                throw invalid("Enter the date until which the guest may stay in Viet Nam (visa or entry stamp).");
            }
            if (until.isBefore(checkOut)) {
                throw invalid("The temporary residence must cover the whole stay: it ends before check-out.");
            }
        }
    }

    /** National residence portal form: home address and reason for staying are required, the rest is optional. */
    private static void validateVietnamese(ResidenceDeclarationRequest r) {
        if (!VietnamDeclarationCatalog.isStayReason(r.getStayReason())) {
            throw invalid("Choose the reason for staying.");
        }
        CountryCatalog.Country addressCountry = CountryCatalog.find(r.getAddressCountryCode());
        if (addressCountry == null) {
            throw invalid("Choose the country of the home address.");
        }
        boolean homeInVietnam = CountryCatalog.isVietnam(addressCountry.code());
        String province = r.getAddressProvince();
        if (province == null || province.isEmpty() || province.length() > 100) {
            throw invalid("Enter the province or city of the home address.");
        }
        if (homeInVietnam && !VietnamDeclarationCatalog.isProvince(province)) {
            throw invalid("Choose the province or city from the list.");
        }
        String ward = r.getAddressWard();
        if (ward == null || ward.isEmpty() || ward.length() > 100) {
            throw invalid("Enter the ward, commune or special zone of the home address.");
        }
        requireMax(r.getAddressDetail(), 300, "The detailed address");
        requireMax(r.getOccupation(), 100, "The occupation");
        requireMax(r.getWorkplace(), 200, "The workplace");
        if (r.getPhone() != null && !r.getPhone().isEmpty() && !r.getPhone().matches("^\\+?[0-9 .()-]{8,20}$")) {
            throw invalid("Check the phone number: 8-20 digits, spaces or + ( ) - . only.");
        }
        if (r.getEthnicity() != null && !r.getEthnicity().isEmpty()
                && !VietnamDeclarationCatalog.isEthnicGroup(r.getEthnicity())) {
            throw invalid("Choose the ethnic group from the list.");
        }
    }

    private static void requireMax(String value, int max, String what) {
        if (value != null && value.length() > max) {
            throw invalid(what + " must not exceed " + max + " characters.");
        }
    }

    private static BusinessException invalid(String message) {
        return new BusinessException("M2-001", message, 400);
    }
}
