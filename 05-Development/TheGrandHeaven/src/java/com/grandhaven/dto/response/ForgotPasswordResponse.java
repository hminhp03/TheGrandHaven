package com.grandhaven.dto.response;

import com.grandhaven.constant.ForgotPasswordStatus;

/**
 * Outcome of a password-reset request, including the link for the development banner.
 *
 * <p>Layer: DTO
 * <p>Module: 1 — Authentication
 * <p>UC: UC01
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public class ForgotPasswordResponse {

    private final ForgotPasswordStatus status;
    private final String resetLink;

    public ForgotPasswordResponse(ForgotPasswordStatus status, String resetLink) {
        this.status = status;
        this.resetLink = resetLink;
    }

    public ForgotPasswordStatus getStatus() { return status; }

    /** The reset link, or {@code null} unless the status is {@link ForgotPasswordStatus#SENT}. */
    public String getResetLink() { return resetLink; }
}
