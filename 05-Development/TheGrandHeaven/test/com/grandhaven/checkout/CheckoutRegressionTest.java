package com.grandhaven.checkout;
import com.grandhaven.constant.PaymentType;
import com.grandhaven.constant.PaymentStatus;
import com.grandhaven.constant.FolioStatus;

import com.grandhaven.dao.*;
import com.grandhaven.dto.request.PaymentRequest;
import com.grandhaven.dto.request.ReconcilePaymentRequest;
import com.grandhaven.constant.ReconciliationOutcome;
import com.grandhaven.dto.request.ReviewRequest;
import com.grandhaven.controller.checkout.SubmitReviewServlet;
import com.grandhaven.controller.checkout.ProcessPaymentServlet;
import com.grandhaven.service.CheckoutService;
import com.grandhaven.service.ReviewService;
import com.grandhaven.dto.response.OccupancyReportResponse;
import com.grandhaven.filter.CheckoutAuthFilter;
import com.grandhaven.model.*;
import com.grandhaven.service.impl.CheckoutServiceImpl;
import com.grandhaven.service.impl.AnalyticsServiceImpl;
import com.grandhaven.service.impl.ReviewServiceImpl;
import com.grandhaven.util.FolioCalculator;
import com.grandhaven.util.VnpayGateway;
import com.grandhaven.util.ReportWorkbook;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.lang.reflect.InvocationHandler;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Dependency-free regression suite. Fakes exercise service transactions, not SQL Server.
 * Layer: Test. Module: 5. UC: UC21, UC22, UC23, UC24, UC25. BR: BR-02, BR-03, BR-07.
 * @author Module 5 Team
 */
public final class CheckoutRegressionTest {
    private static int passed;
    @FunctionalInterface interface Test { void run() throws Exception; }
    private static void test(String name,Test body) throws Exception {
        body.run(); passed++; System.out.println("PASS "+name);
    }
    private static void check(boolean value) { if(!value) throw new AssertionError(); }
    private static void money(String expected,BigDecimal actual) { check(new BigDecimal(expected).compareTo(actual)==0); }
    private static void fails(Class<? extends Throwable> type,Test body) throws Exception {
        try { body.run(); } catch(Throwable e) { if(type.isInstance(e)) return; throw new AssertionError(e); }
        throw new AssertionError("Expected "+type.getSimpleName());
    }
    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type,InvocationHandler handler) {
        return (T)Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},handler);
    }
    private static Payment paid(String type,String amount) {
        Payment p=new Payment(); p.setPaymentType(PaymentType.fromDbValue(type)); p.setAmount(new BigDecimal(amount)); p.setPaymentStatus(PaymentStatus.COMPLETED); return p;
    }
    private static FolioLineItem charge(String module,String type,String amount) {
        FolioLineItem l=new FolioLineItem(); l.setSourceModule(module); l.setChargeType(type); l.setAmount(new BigDecimal(amount)); return l;
    }
    private static Folio copy(Folio f) {
        Folio c=new Folio(); c.setFolioId(f.getFolioId()); c.setRoomBookingId(f.getRoomBookingId()); c.setFolioStatus(f.getFolioStatus());
        c.setTotalPackageCost(f.getTotalPackageCost()); c.setTotalExtraSpa(f.getTotalExtraSpa()); c.setTotalExtraFb(f.getTotalExtraFb());
        c.setTotalMinibar(f.getTotalMinibar()); c.setTotalLaundry(f.getTotalLaundry()); c.setDepositPaid(f.getDepositPaid()); c.setBalanceDue(f.getBalanceDue()); return c;
    }
    private static int filterStatus(String path,String role,String method,boolean token) throws Exception {
        Map<String,Object> attributes=new HashMap<>(); attributes.put("accountId",1); attributes.put("role",role); attributes.put("checkoutCsrf","test-token");
        HttpSession session=proxy(HttpSession.class,(o,m,a)-> {
            if(m.getName().equals("getAttribute")) return attributes.get(a[0]);
            if(m.getName().equals("setAttribute")) attributes.put((String)a[0],a[1]); return null;
        });
        HttpServletRequest request=proxy(HttpServletRequest.class,(o,m,a)-> {
            switch(m.getName()) {
                case "getRequestURI": return path;
                case "getContextPath": return "";
                case "getSession": return session;
                case "getMethod": return method;
                case "getParameter": return token?"test-token":null;
                default: return null;
            }
        });
        int[] result={0};
        HttpServletResponse response=proxy(HttpServletResponse.class,(o,m,a)-> { if(m.getName().equals("sendError")) result[0]=(Integer)a[0]; return null; });
        new com.grandhaven.filter.EncodingFilter().doFilter(request,response,(encodedRequest,encodedResponse) -> new CheckoutAuthFilter().doFilter(encodedRequest,encodedResponse,(authorizedRequest,authorizedResponse) -> new com.grandhaven.filter.CsrfFilter().doFilter(authorizedRequest,authorizedResponse,(req,res)->result[0]=200))); return result[0];
    }
    private static HttpServletRequest postRequest(Map<String,String> parameters) {
        HttpSession session=proxy(HttpSession.class,(o,m,a)->m.getName().equals("getAttribute")?1:null);
        return proxy(HttpServletRequest.class,(o,m,a)-> {
            switch(m.getName()) {
                case "getSession": return session;
                case "getMethod": return "POST";
                case "getParameter": return parameters.get(a[0]);
                case "getContextPath": return "";
                default: return null;
            }
        });
    }
    private static final class Fixture {
        Folio folio=new Folio(); List<Payment> payments=new ArrayList<>(); List<FolioLineItem> lines=new ArrayList<>();
        boolean pending,denied,failVilla,dirty; boolean lastRoom=true; String roomStatus="Checked-In"; int commits,rollbacks,audits,loyaltyPoints;
        final CheckoutServiceImpl service;
        Fixture() {
            folio.setFolioId(10); folio.setRoomBookingId(20); folio.setFolioStatus(FolioStatus.OPEN);
            folio.setTotalPackageCost(new BigDecimal("100")); folio.setTotalExtraSpa(BigDecimal.ZERO); folio.setTotalExtraFb(BigDecimal.ZERO);
            folio.setTotalMinibar(BigDecimal.ZERO); folio.setTotalLaundry(BigDecimal.ZERO);
            FolioDao f=proxy(FolioDao.class,(o,m,a)-> {
                switch(m.getName()) {
                    case "findByRoomBookingId": case "findById": return copy(folio);
                    case "hasPendingSpaOrders": case "hasPendingFbOrders": return pending;
                    case "update": folio=copy((Folio)a[1]); return null;
                    case "updateStatus": folio.setFolioStatus(FolioStatus.fromDbValue((String)a[2])); return null;
                    default: throw new UnsupportedOperationException(m.getName());
                }
            });
            FolioLineItemDao l=proxy(FolioLineItemDao.class,(o,m,a)->new ArrayList<>(lines));
            PaymentDao p=proxy(PaymentDao.class,(o,m,a)-> {
                if(m.getName().equals("findByFolioId")) return new ArrayList<>(payments);
                if(m.getName().equals("insert")) { payments.add((Payment)a[1]); return null; }
                throw new UnsupportedOperationException(m.getName());
            });
            BookingDao b=proxy(BookingDao.class,(o,m,a)-> { Booking value=new Booking(); value.setBookingId(30); return value; });
            RoomBookingDao r=proxy(RoomBookingDao.class,(o,m,a)-> {
                if(m.getName().equals("findById")) { RoomBooking room=new RoomBooking(); room.setBookingId(30); room.setRoomBookingId(20); room.setVillaId(40); room.setStatus(roomStatus); return room; }
                if(m.getName().equals("updateStatus")) roomStatus=(String)a[2]; return null;
            });
            VillaDao v=proxy(VillaDao.class,(o,m,a)-> { if(failVilla) throw new SQLException("Injected villa failure"); dirty=true; return null; });
            CheckoutDao c=proxy(CheckoutDao.class,(o,m,a)-> {
                switch(m.getName()) {
                    case "requireRole": if(denied) throw new SecurityException(); return null;
                    case "lockRoom": return null;
                    case "finishBooking": return lastRoom;
                    case "awardLoyalty": loyaltyPoints+=(Integer)a[2]; return null;
                    case "audit": audits++; return null;
                    case "requireNoGatewayPayment":
                        if(payments.stream().anyMatch(x->PaymentStatus.PENDING.equals(x.getPaymentStatus()) || PaymentStatus.PENDING_RECONCILIATION.equals(x.getPaymentStatus()))) throw new IllegalStateException();
                        return null;
                    case "findGatewayPayment":
                    case "findFinalPayment":
                        String method = m.getName().equals("findGatewayPayment") ? "VNPay" : (String) a[2];
                        for (Payment value : payments) {
                            if (Objects.equals(value.getGatewayRef(), a[1])
                                    && value.getPaymentMethod() != null
                                    && method.equals(value.getPaymentMethod().toDbValue())) {
                                PaymentRequest dto = request(value.getAmount().toPlainString());
                                dto.setGatewayRef(value.getGatewayRef());
                                dto.setPaymentMethod(method);
                                dto.setPaymentStatus(value.getPaymentStatus().getDbValue());
                                dto.setRoomBookingId(20);
                                return dto;
                            }
                        }
                        return null;
                    case "updateFinalPaymentStatus":
                        for (Payment value : payments) {
                            if (Objects.equals(value.getGatewayRef(), a[1])
                                    && ((String) a[2]).equals(value.getPaymentMethod().toDbValue())
                                    && Set.of(PaymentStatus.PENDING, PaymentStatus.PENDING_RECONCILIATION)
                                            .contains(value.getPaymentStatus())) {
                                value.setPaymentStatus(PaymentStatus.fromDbValue((String) a[3]));
                                return null;
                            }
                        }
                        throw new SQLException("Payment state changed.");
                    case "updateGatewayPayment":
                        for(Payment value:payments) if(Objects.equals(value.getGatewayRef(),a[1])) value.setPaymentStatus(PaymentStatus.fromDbValue((String)a[2]));
                        return null;
                    default: throw new UnsupportedOperationException(m.getName());
                }
            });
            service=new CheckoutServiceImpl(f,l,p,b,r,v,c,()-> {
                Folio original=copy(folio); List<Payment> old=new ArrayList<>(payments); String room=roomStatus; boolean wasDirty=dirty; int logCount=audits; int oldPoints=loyaltyPoints;
                return proxy(Connection.class,(o,m,a)-> {
                    if(m.getName().equals("commit")) commits++;
                    if(m.getName().equals("rollback")) { rollbacks++; folio=original; payments=old; roomStatus=room; dirty=wasDirty; audits=logCount; loyaltyPoints=oldPoints; }
                    return null;
                });
            },proxy(AuditLogDao.class,(o,m,a)-> { audits++; return null; }));
        }
        PaymentRequest request(String amount) {
            PaymentRequest p=new PaymentRequest(); p.setAccountId(1); p.setFolioId(10); p.setPaymentMethod("Cash"); p.setAmount(new BigDecimal(amount)); return p;
        }
        void finalizeBill() throws Exception { service.finalizeInvoice(20,1); }
        Map<String,String> notification(boolean success) {
            Payment p=payments.get(payments.size()-1);
            Map<String,String> values=new TreeMap<>(); values.put("vnp_TmnCode",System.getenv("VNPAY_TMN_CODE"));
            values.put("vnp_TxnRef",p.getGatewayRef()); values.put("vnp_Amount",p.getAmount().movePointRight(2).toBigIntegerExact().toString());
            values.put("vnp_ResponseCode",success?"00":"24"); values.put("vnp_TransactionStatus",success?"00":"02");
            values.put("vnp_SecureHash",VnpayGateway.sign(VnpayGateway.canonical(values),System.getenv("VNPAY_HASH_SECRET"))); return values;
        }
    }
    private static ReconcilePaymentRequest reconciliation(Fixture fixture, ReconciliationOutcome outcome, String amount) {
        ReconcilePaymentRequest request = new ReconcilePaymentRequest();
        request.setAccountId(1); request.setRoomBookingId(20);
        request.setGatewayReference(fixture.payments.get(0).getGatewayRef());
        request.setOutcome(outcome); request.setConfirmedAmount(new BigDecimal(amount));
        request.setEvidenceReference("BANK-TEST-0001"); request.setBankVerified(true);
        return request;
    }
    public static void main(String[] args) throws Exception {
        test("VNPay URL forces card but lets VNPay select a QR-capable method",()-> {
            String cardUrl=VnpayGateway.createPaymentUrl("GH-TEST-CARD",new BigDecimal("100"),"127.0.0.1",VnpayGateway.CREDIT_CARD_BANK_CODE);
            String qrUrl=VnpayGateway.createPaymentUrl("GH-TEST-QR",new BigDecimal("100"),"127.0.0.1",VnpayGateway.GATEWAY_SELECTION_BANK_CODE);
            check(cardUrl.contains("vnp_BankCode=INTCARD"));
            check(!qrUrl.contains("vnp_BankCode="));
        });
        test("bank-confirmed abandoned attempt permits cash retry",()-> {
            Fixture fixture=new Fixture(); fixture.finalizeBill();
            fixture.service.startVnpayPayment(fixture.request("100"),20,"127.0.0.1");
            fixture.service.reconcilePayment(reconciliation(fixture,ReconciliationOutcome.NOT_RECEIVED,"0"));
            check(fixture.payments.get(0).getPaymentStatus()==PaymentStatus.FAILED);
            fixture.finalizeBill(); fixture.service.processFinalPaymentAndCheckout(fixture.request("100"),20);
            check(fixture.folio.getFolioStatus()==FolioStatus.PAID);
        });
        test("Sandbox retry needs only an unpaid declaration and preserves attempt history", () -> {
            Fixture fixture = new Fixture();
            fixture.finalizeBill();
            fixture.service.startVnpayPayment(fixture.request("100"), 20, "127.0.0.1");
            String reference = fixture.payments.get(0).getGatewayRef();
            fixture.service.retryUnpaidSandboxPayment(20, reference, 1, true);
            check(fixture.payments.get(0).getPaymentStatus() == PaymentStatus.FAILED);
            check(fixture.folio.getFolioStatus() == FolioStatus.OPEN);
            check(fixture.payments.size() == 1 && "Checked-In".equals(fixture.roomStatus));
            fixture.finalizeBill();
            fixture.service.startVnpayPayment(fixture.request("100"), 20, "127.0.0.1");
            check(fixture.payments.size() == 2);
            check(!reference.equals(fixture.payments.get(1).getGatewayRef()));
        });
        test("Sandbox retry rejects missing consent QR and reconciliation states", () -> {
            Fixture fixture = new Fixture();
            fixture.finalizeBill();
            fixture.service.startVnpayPayment(fixture.request("100"), 20, "127.0.0.1");
            String reference = fixture.payments.get(0).getGatewayRef();
            fails(IllegalArgumentException.class,
                    () -> fixture.service.retryUnpaidSandboxPayment(20, reference, 1, false));
            fails(IllegalArgumentException.class,
                    () -> fixture.service.retryUnpaidSandboxPayment(20, "VQR1R20X" + "a".repeat(32), 1, true));
            fixture.payments.get(0).setPaymentStatus(PaymentStatus.PENDING_RECONCILIATION);
            fails(IllegalStateException.class,
                    () -> fixture.service.retryUnpaidSandboxPayment(20, reference, 1, true));
            check(fixture.payments.get(0).getPaymentStatus() == PaymentStatus.PENDING_RECONCILIATION);
        });
        test("Sandbox retry checks room role paid folio and processed attempt", () -> {
            Fixture fixture = new Fixture();
            fixture.finalizeBill();
            fixture.service.startVnpayPayment(fixture.request("100"), 20, "127.0.0.1");
            String reference = fixture.payments.get(0).getGatewayRef();
            fails(IllegalArgumentException.class,
                    () -> fixture.service.retryUnpaidSandboxPayment(21, reference, 1, true));
            fixture.denied = true;
            fails(SecurityException.class,
                    () -> fixture.service.retryUnpaidSandboxPayment(20, reference, 1, true));
            fixture.denied = false;
            fixture.folio.setFolioStatus(FolioStatus.PAID);
            fails(IllegalStateException.class,
                    () -> fixture.service.retryUnpaidSandboxPayment(20, reference, 1, true));
            fixture.folio.setFolioStatus(FolioStatus.FINALIZED);
            fixture.payments.get(0).setPaymentStatus(PaymentStatus.COMPLETED);
            fails(IllegalStateException.class,
                    () -> fixture.service.retryUnpaidSandboxPayment(20, reference, 1, true));
            check(fixture.payments.get(0).getPaymentStatus() == PaymentStatus.COMPLETED);
        });
        test("Sandbox retry form passes authenticated actor and explicit declaration", () -> {
            boolean[] called = {false};
            String[] redirect = {null};
            CheckoutService facade = proxy(CheckoutService.class, (o, method, arguments) -> {
                check(method.getName().equals("retryUnpaidSandboxPayment"));
                check((Integer) arguments[0] == 20 && (Integer) arguments[2] == 1);
                check("GH1R20Xtest".equals(arguments[1]) && Boolean.TRUE.equals(arguments[3]));
                called[0] = true;
                return null;
            });
            HttpServletResponse response = proxy(HttpServletResponse.class, (o, method, arguments) -> {
                if (method.getName().equals("sendRedirect")) redirect[0] = (String) arguments[0];
                return null;
            });
            new com.grandhaven.controller.checkout.GenerateInvoiceServlet(facade).service(
                    postRequest(Map.of("roomBookingId", "20", "action", "retrySandbox",
                            "gatewayReference", "GH1R20Xtest", "confirmedUnpaid", "on")), response);
            check(called[0] && "/checkout/invoice?roomBookingId=20".equals(redirect[0]));
        });
        test("verified unpaid VNPay attempt permits a new gateway attempt", () -> {
            Fixture fixture = new Fixture();
            fixture.finalizeBill();
            fixture.service.startVnpayPayment(fixture.request("100"), 20, "127.0.0.1");
            String oldReference = fixture.payments.get(0).getGatewayRef();
            fixture.service.reconcilePayment(reconciliation(fixture, ReconciliationOutcome.NOT_RECEIVED, "0"));
            check(fixture.folio.getFolioStatus() == FolioStatus.OPEN);
            check(fixture.payments.get(0).getPaymentStatus() == PaymentStatus.FAILED);
            fixture.finalizeBill();
            fixture.service.startVnpayPayment(fixture.request("100"), 20, "127.0.0.1");
            check(fixture.payments.size() == 2);
            check(!oldReference.equals(fixture.payments.get(1).getGatewayRef()));
            check(fixture.payments.get(1).getPaymentStatus() == PaymentStatus.PENDING);
            check("Checked-In".equals(fixture.roomStatus));
        });
        test("verified unpaid VietQR attempts can be retried without deleting history", () -> {
            for (PaymentStatus status : List.of(PaymentStatus.PENDING, PaymentStatus.PENDING_RECONCILIATION)) {
                Fixture fixture = new Fixture();
                fixture.finalizeBill();
                Payment transfer = paid("Final Settlement", "100");
                transfer.setPaymentMethod(com.grandhaven.constant.PaymentMethod.BANK_TRANSFER);
                transfer.setPaymentStatus(status);
                transfer.setGatewayRef("VQR1R20X" + "a".repeat(32));
                fixture.payments.add(transfer);
                ReconcilePaymentRequest request = reconciliation(fixture, ReconciliationOutcome.NOT_RECEIVED, "0");
                request.setBankVerified(false);
                fails(IllegalArgumentException.class, () -> fixture.service.reconcilePayment(request));
                check(transfer.getPaymentStatus() == status);
                request.setBankVerified(true);
                fixture.service.reconcilePayment(request);
                check(transfer.getPaymentStatus() == PaymentStatus.FAILED);
                check(fixture.folio.getFolioStatus() == FolioStatus.OPEN);
                money("100", fixture.service.generateConsolidatedInvoice(20, 1).getBalanceDue());
                fixture.finalizeBill();
                fixture.service.startVnpayPayment(fixture.request("100"), 20, "127.0.0.1");
                check(fixture.payments.size() == 2 && "Checked-In".equals(fixture.roomStatus));
            }
        });
        test("VietQR reconciliation rejects wrong amount room role and repeated confirmation", () -> {
            Fixture fixture = new Fixture();
            fixture.finalizeBill();
            Payment transfer = paid("Final Settlement", "100");
            transfer.setPaymentMethod(com.grandhaven.constant.PaymentMethod.BANK_TRANSFER);
            transfer.setPaymentStatus(PaymentStatus.PENDING);
            transfer.setGatewayRef("VQR1R20X" + "b".repeat(32));
            fixture.payments.add(transfer);
            ReconcilePaymentRequest request = reconciliation(fixture, ReconciliationOutcome.RECEIVED, "99");
            fails(IllegalArgumentException.class, () -> fixture.service.reconcilePayment(request));
            request.setConfirmedAmount(new BigDecimal("100"));
            request.setRoomBookingId(21);
            fails(IllegalArgumentException.class, () -> fixture.service.reconcilePayment(request));
            request.setRoomBookingId(20);
            fixture.denied = true;
            fails(SecurityException.class, () -> fixture.service.reconcilePayment(request));
            fixture.denied = false;
            fixture.service.reconcilePayment(request);
            check(transfer.getPaymentStatus() == PaymentStatus.COMPLETED);
            money("0", fixture.service.generateConsolidatedInvoice(20, 1).getBalanceDue());
            request.setOutcome(ReconciliationOutcome.NOT_RECEIVED);
            request.setConfirmedAmount(BigDecimal.ZERO);
            fails(IllegalStateException.class, () -> fixture.service.reconcilePayment(request));
            check(transfer.getPaymentStatus() == PaymentStatus.COMPLETED);
        });
        test("reconciliation requires bank verification and evidence",()-> {
            Fixture fixture=new Fixture(); fixture.finalizeBill(); fixture.service.startVnpayPayment(fixture.request("100"),20,"127.0.0.1");
            var request=reconciliation(fixture,ReconciliationOutcome.NOT_RECEIVED,"0"); request.setBankVerified(false);
            fails(IllegalArgumentException.class,()->fixture.service.reconcilePayment(request));
            request.setBankVerified(true); request.setEvidenceReference("");
            fails(IllegalArgumentException.class,()->fixture.service.reconcilePayment(request));
            check(fixture.payments.get(0).getPaymentStatus()==PaymentStatus.PENDING);
        });
        test("reconciliation rejects foreign room and incorrect captured amount",()-> {
            Fixture fixture=new Fixture(); fixture.finalizeBill(); fixture.service.startVnpayPayment(fixture.request("100"),20,"127.0.0.1");
            var request=reconciliation(fixture,ReconciliationOutcome.RECEIVED,"99");
            fails(IllegalArgumentException.class,()->fixture.service.reconcilePayment(request));
            request.setConfirmedAmount(new BigDecimal("100")); request.setRoomBookingId(21);
            fails(IllegalArgumentException.class,()->fixture.service.reconcilePayment(request));
            fixture.denied=true; request.setRoomBookingId(20);
            fails(SecurityException.class,()->fixture.service.reconcilePayment(request));
        });
        test("captured late-charge reconciliation recognizes funds and collects only difference",()-> {
            Fixture fixture=new Fixture(); fixture.finalizeBill(); fixture.service.startVnpayPayment(fixture.request("100"),20,"127.0.0.1");
            fixture.lines.add(charge("M3","Spa","10"));
            fixture.service.handleVnpayNotification(fixture.notification(true));
            check(fixture.payments.get(0).getPaymentStatus()==PaymentStatus.PENDING_RECONCILIATION);
            var request=reconciliation(fixture,ReconciliationOutcome.RECEIVED,"100");
            fixture.service.reconcilePayment(request);
            money("10",fixture.service.generateConsolidatedInvoice(20,1).getBalanceDue());
            fails(IllegalStateException.class,()->fixture.service.reconcilePayment(request));
            fixture.finalizeBill(); fixture.service.processFinalPaymentAndCheckout(fixture.request("10"),20);
            money("0",fixture.service.generateConsolidatedInvoice(20,1).getBalanceDue());
        });
        test("captured reconciliation allows dispute adjustment and refund",()-> {
            Fixture fixture=new Fixture(); fixture.finalizeBill(); fixture.service.startVnpayPayment(fixture.request("100"),20,"127.0.0.1");
            fixture.service.reconcilePayment(reconciliation(fixture,ReconciliationOutcome.RECEIVED,"100"));
            fixture.folio.setTotalPackageCost(new BigDecimal("80"));
            fixture.finalizeBill(); fixture.service.processFinalPaymentAndCheckout(fixture.request("20"),20);
            check(fixture.payments.get(1).getPaymentType()==PaymentType.REFUND);
        });
        test("loyalty awarded once and only on last room",()-> {
            int points=Integer.parseInt(System.getenv("GH_LOYALTY_POINTS_PER_STAY"));
            Fixture fixture=new Fixture(); fixture.finalizeBill(); fixture.service.processFinalPaymentAndCheckout(fixture.request("100"),20);
            check(fixture.loyaltyPoints==points);
            fails(IllegalStateException.class,()->fixture.service.processFinalPaymentAndCheckout(fixture.request("100"),20));
            check(fixture.loyaltyPoints==points);
            Fixture other=new Fixture(); other.lastRoom=false; other.finalizeBill(); other.service.processFinalPaymentAndCheckout(other.request("100"),20);
            check(other.loyaltyPoints==0);
        });
        test("checkout failure rolls back loyalty",()-> {
            Fixture fixture=new Fixture(); fixture.finalizeBill(); fixture.failVilla=true;
            fails(SQLException.class,()->fixture.service.processFinalPaymentAndCheckout(fixture.request("100"),20));
            check(fixture.loyaltyPoints==0);
        });
        test("review POST ignores forged guest profile and uses session account",()-> {
            boolean[] submitted={false}; String[] redirect={null};
            ReviewService facade=proxy(ReviewService.class,(o,m,a)-> {
                check(m.getName().equals("submitReview")); ReviewRequest r=(ReviewRequest)a[0];
                check(r.getAccountId()==1 && r.getGuestProfileId()==0 && r.getBookingId()==30); submitted[0]=true; return true;
            });
            HttpServletResponse response=proxy(HttpServletResponse.class,(o,m,a)-> { if(m.getName().equals("sendRedirect")) redirect[0]=(String)a[0]; return null; });
            new SubmitReviewServlet(facade).service((jakarta.servlet.ServletRequest)postRequest(Map.of("bookingId","30","starRating","5","reviewText","Very good service","guestProfileId","999")),response);
            check(submitted[0] && "/guest/reviews/new?bookingId=30".equals(redirect[0]));
        });
        test("payment POST sends credit card to VNPay and rejects unknown methods",()-> {
            boolean[] submitted={false}; String[] redirect={null}; String[] error={null};
            CheckoutService facade=proxy(CheckoutService.class,(o,m,a)-> {
                check(m.getName().equals("startVnpayPayment")); PaymentRequest p=(PaymentRequest)a[0];
                check(p.getAccountId()==1 && p.getFolioId()==10 && (Integer)a[1]==20);
                check(VnpayGateway.GATEWAY_SELECTION_BANK_CODE.equals(a[3])); submitted[0]=true;
                return "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
            });
            HttpServletResponse response=proxy(HttpServletResponse.class,(o,m,a)-> { if(m.getName().equals("sendRedirect")) redirect[0]=(String)a[0]; return null; });
            new ProcessPaymentServlet(facade).service((jakarta.servlet.ServletRequest)postRequest(Map.of("folioId","10","roomBookingId","20","amount","100","paymentMethod","CREDIT_CARD","accountId","999")),response);
            check(submitted[0] && "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html".equals(redirect[0]));
            // The legacy QR_CODE value is no longer a VNPay option (QR is the local VietQR transfer): rejected before any gateway call.
            submitted[0]=false; redirect[0]=null;
            new ProcessPaymentServlet(facade).service((jakarta.servlet.ServletRequest)postRequest(Map.of("folioId","10","roomBookingId","20","amount","100","paymentMethod","QR_CODE")),response);
            check(!submitted[0] && "/checkout/invoice?roomBookingId=20".equals(redirect[0]));
        });
        test("route aliases reject guest checkout and receptionist analytics",()-> {
            check(filterStatus("/checkout/payment","Guest","POST",true)==403);
            check(filterStatus("/guest/folio","Guest","GET",false)==200);
            check(filterStatus("/guest/folio","Receptionist","GET",false)==403);
            check(filterStatus("/guest/folio","Admin","GET",false)==403);
            check(filterStatus("/checkout/dashboard","Receptionist","GET",false)==403);
            check(filterStatus("/admin/analytics/revenue","Admin","GET",false)==200);
        });
        test("CSRF required and direct JSP access blocked",()-> {
            check(filterStatus("/checkout/payment","Receptionist","POST",false)==403);
            check(filterStatus("/checkout/payment","Receptionist","POST",true)==200);
            check(filterStatus("/checkout/payment","Admin","POST",true)==200);
            check(filterStatus("/checkout/payment","Admin","POST",false)==403);
            check(filterStatus("/reception/checkout/invoice","Admin","GET",false)==200);
            check(filterStatus("/views/checkout/invoice.jsp","Receptionist","GET",false)==404);
        });
        test("invoice GET never finalizes",()-> { Fixture f=new Fixture(); f.service.generateConsolidatedInvoice(20,1); check(FolioStatus.OPEN.equals(f.folio.getFolioStatus())); });
        test("explicit confirmation finalizes",()-> { Fixture f=new Fixture(); f.finalizeBill(); check(FolioStatus.FINALIZED.equals(f.folio.getFolioStatus())); });
        test("pending orders block finalization",()-> { Fixture f=new Fixture(); f.pending=true; fails(IllegalStateException.class,f::finalizeBill); check(FolioStatus.OPEN.equals(f.folio.getFolioStatus())); });
        test("pending orders block settlement",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.pending=true; fails(IllegalStateException.class,()->f.service.processFinalPaymentAndCheckout(f.request("100"),20)); check(f.payments.isEmpty()); });
        test("unconfirmed invoice blocks settlement",()-> { Fixture f=new Fixture(); fails(IllegalStateException.class,()->f.service.processFinalPaymentAndCheckout(f.request("100"),20)); });
        test("tampered amount cannot close folio",()-> { Fixture f=new Fixture(); f.finalizeBill(); fails(IllegalArgumentException.class,()->f.service.processFinalPaymentAndCheckout(f.request("1"),20)); check(f.payments.isEmpty() && !f.dirty); });
        test("folio-room mismatch rejected",()-> { Fixture f=new Fixture(); f.finalizeBill(); PaymentRequest p=f.request("100"); p.setFolioId(999); fails(IllegalArgumentException.class,()->f.service.processFinalPaymentAndCheckout(p,20)); });
        test("room must still be checked in",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.roomStatus="Reserved"; fails(IllegalStateException.class,()->f.service.processFinalPaymentAndCheckout(f.request("100"),20)); });
        test("cash settlement and Paid receipt stay zero",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.service.processFinalPaymentAndCheckout(f.request("100"),20); check(f.dirty && "Checked-Out".equals(f.roomStatus)); money("0",f.service.generateConsolidatedInvoice(20,1).getBalanceDue()); check(FolioStatus.PAID.equals(f.folio.getFolioStatus())); });
        test("repeated POST cannot create another payment",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.service.processFinalPaymentAndCheckout(f.request("100"),20); fails(IllegalStateException.class,()->f.service.processFinalPaymentAndCheckout(f.request("100"),20)); check(f.payments.size()==1); });
        test("villa failure rolls back payment and folio",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.failVilla=true; fails(SQLException.class,()->f.service.processFinalPaymentAndCheckout(f.request("100"),20)); check(f.payments.isEmpty() && FolioStatus.FINALIZED.equals(f.folio.getFolioStatus()) && "Checked-In".equals(f.roomStatus) && f.rollbacks==1); });
        test("DAO authorization denied",()-> { Fixture f=new Fixture(); f.denied=true; fails(SecurityException.class,()->f.service.generateConsolidatedInvoice(20,1)); check(f.audits==0); });
        test("multiple M2 lines and deposits sum",()-> { Fixture f=new Fixture(); f.lines.add(charge("M2","Package","60")); f.lines.add(charge("M2","Package","40")); f.payments.add(paid("Deposit","20")); f.payments.add(paid("Deposit","30")); var r=f.service.generateConsolidatedInvoice(20,1); money("100",r.getTotalPackageCost()); money("50",r.getDepositPaid()); money("50",r.getBalanceDue()); });
        test("point of use not counted twice",()-> { Fixture f=new Fixture(); f.lines.add(charge("M4","Food","20")); f.payments.add(paid("Point of Use","20")); money("100",f.service.generateConsolidatedInvoice(20,1).getBalanceDue()); });
        test("fully covered deposit allows zero settlement",()-> { Fixture f=new Fixture(); f.payments.add(paid("Deposit","100")); f.finalizeBill(); f.service.processFinalPaymentAndCheckout(f.request("0"),20); check(FolioStatus.PAID.equals(f.folio.getFolioStatus())); });
        test("excess deposit requires recorded refund",()-> { Fixture f=new Fixture(); f.payments.add(paid("Deposit","120")); f.finalizeBill(); f.service.processFinalPaymentAndCheckout(f.request("20"),20); check(PaymentType.REFUND.equals(f.payments.get(1).getPaymentType())); money("0",f.service.generateConsolidatedInvoice(20,1).getBalanceDue()); });
        test("late charge invalidates confirmed snapshot",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.lines.add(charge("M3","Spa","10")); fails(IllegalStateException.class,()->f.service.processFinalPaymentAndCheckout(f.request("100"),20)); });
        test("card requires actual POS reference",()-> { Fixture f=new Fixture(); f.finalizeBill(); PaymentRequest p=f.request("100"); p.setPaymentMethod("Credit Card"); fails(IllegalArgumentException.class,()->f.service.processFinalPaymentAndCheckout(p,20)); });
        test("review server validates stars and minimum content",()-> { fails(IllegalArgumentException.class,()->ReviewServiceImpl.validateContent(0,"Valid long review")); fails(IllegalArgumentException.class,()->ReviewServiceImpl.validateContent(5," ")); ReviewServiceImpl.validateContent(5,"Very good service"); });
        test("occupancy and therapist percentages",()-> { check(AnalyticsServiceImpl.percentage(217,310)==70); check(AnalyticsServiceImpl.percentage(120*60,160*60)==75); check(AnalyticsServiceImpl.percentage(1,0)==0); });
        test("HMAC SHA512 known vector",()-> { check(VnpayGateway.sign("The quick brown fox jumps over the lazy dog","key").equals("b42af09057bac1e2d41708e48a902e09b5ff7f12ab428a4fe86653c73dd248fb82f948a549f7b791a5b41915ee4d1ec3935357e4e2317250d0372afa2ebeeb3a")); });
        test("signed callback rejects changed amount",()-> { Map<String,String> p=new TreeMap<>(); p.put("vnp_TmnCode","TEST"); p.put("vnp_Amount","10000"); p.put("vnp_SecureHash",VnpayGateway.sign(VnpayGateway.canonical(p),"secret")); check(VnpayGateway.verify(p,"TEST","secret")); p.put("vnp_Amount","100"); check(!VnpayGateway.verify(p,"TEST","secret")); });
        test("Sandbox return completes checkout once and tolerates a later IPN",()-> {
            Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1");
            Map<String,String> n=f.notification(true);
            check(FolioStatus.PAID.equals(f.service.handleVnpaySandboxReturn(n,1).getFolioStatus()));
            int points=f.loyaltyPoints;
            check(FolioStatus.PAID.equals(f.service.handleVnpaySandboxReturn(n,1).getFolioStatus()));
            check("02".equals(f.service.handleVnpayNotification(n)));
            check(f.payments.size()==1 && f.loyaltyPoints==points && f.dirty);
        });
        test("Sandbox return rejects forged signature before settlement",()-> {
            Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1");
            Map<String,String> n=f.notification(true); n.put("vnp_SecureHash","0".repeat(128));
            fails(IllegalArgumentException.class,()->f.service.handleVnpaySandboxReturn(n,1));
            check(PaymentStatus.PENDING.equals(f.payments.get(0).getPaymentStatus()) && !f.dirty);
        });
        test("Sandbox return rejects another account and revoked receptionist role",()-> {
            Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1");
            Map<String,String> n=f.notification(true);
            fails(SecurityException.class,()->f.service.handleVnpaySandboxReturn(n,2));
            f.denied=true; fails(SecurityException.class,()->f.service.handleVnpaySandboxReturn(n,1));
            check(PaymentStatus.PENDING.equals(f.payments.get(0).getPaymentStatus()) && !f.dirty);
        });
        test("Sandbox return verifies captured amount even with a valid signature",()-> {
            Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1");
            Map<String,String> n=f.notification(true); n.put("vnp_Amount","1"); n.remove("vnp_SecureHash");
            n.put("vnp_SecureHash",VnpayGateway.sign(VnpayGateway.canonical(n),System.getenv("VNPAY_HASH_SECRET")));
            fails(IllegalArgumentException.class,()->f.service.handleVnpaySandboxReturn(n,1));
            check(PaymentStatus.PENDING.equals(f.payments.get(0).getPaymentStatus()) && !f.dirty);
        });
        test("Sandbox return preserves reconciliation when services are unfinished",()-> {
            Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1");
            f.pending=true; f.service.handleVnpaySandboxReturn(f.notification(true),1);
            check(PaymentStatus.PENDING_RECONCILIATION.equals(f.payments.get(0).getPaymentStatus()) && !f.dirty);
        });
        test("Sandbox cancelled return cannot close the stay",()-> {
            Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1");
            f.service.handleVnpaySandboxReturn(f.notification(false),1);
            check(PaymentStatus.FAILED.equals(f.payments.get(0).getPaymentStatus()) && !f.dirty);
        });
        test("VNPay start stays pending, signed IPN settles once",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1"); check(PaymentStatus.PENDING.equals(f.payments.get(0).getPaymentStatus()) && !f.dirty); Map<String,String> n=f.notification(true); check("00".equals(f.service.handleVnpayNotification(n))); check(FolioStatus.PAID.equals(f.folio.getFolioStatus())); check("02".equals(f.service.handleVnpayNotification(n))); check(f.payments.size()==1); });
        test("VNPay failure leaves guest checked in",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1"); check("00".equals(f.service.handleVnpayNotification(f.notification(false)))); check(PaymentStatus.FAILED.equals(f.payments.get(0).getPaymentStatus()) && "Checked-In".equals(f.roomStatus)); });
        test("pending VNPay blocks a second cash charge",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1"); fails(IllegalStateException.class,()->f.service.processFinalPaymentAndCheckout(f.request("100"),20)); });
        test("captured payment with changed orders enters reconciliation",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1"); f.pending=true; check("00".equals(f.service.handleVnpayNotification(f.notification(true)))); check(PaymentStatus.PENDING_RECONCILIATION.equals(f.payments.get(0).getPaymentStatus()) && !f.dirty); });
        test("reconciled signed IPN can finish after pending orders resolve",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1"); Map<String,String> n=f.notification(true); f.pending=true; f.service.handleVnpayNotification(n); f.pending=false; check("00".equals(f.service.handleVnpayNotification(n))); check(FolioStatus.PAID.equals(f.folio.getFolioStatus())); });
        test("extra deposit cannot turn captured payment into a refund checkout",()-> { Fixture f=new Fixture(); f.finalizeBill(); f.service.startVnpayPayment(f.request("100"),20,"127.0.0.1"); Map<String,String> n=f.notification(true); f.payments.add(paid("Deposit","200")); check("00".equals(f.service.handleVnpayNotification(n))); check(PaymentStatus.PENDING_RECONCILIATION.equals(f.payments.get(0).getPaymentStatus()) && !f.dirty); });
        test("Excel workbook generated for independent validation",()-> { OccupancyReportResponse r=new OccupancyReportResponse(); r.setYear(2026); r.setMonth(10); r.setTotalVillas(1); r.setOverallOccupancyRate(70); r.getVillaOccupancyList().add(new OccupancyReportResponse.VillaOccupancyItem(1,"Villa <&> =1+1",21,30,70)); var t=new OccupancyReportResponse.TherapistUtilizationItem(); t.setTherapistName("Nguyễn An"); t.setCompletedMinutes(7200); t.setAvailableMinutes(9600); t.setUtilizationRate(75); r.getTherapistUtilizationList().add(t); Files.write(Path.of(args[0]),ReportWorkbook.create(r)); });
        System.out.println("RESULT: "+passed+" regression checks passed.");
    }
}
