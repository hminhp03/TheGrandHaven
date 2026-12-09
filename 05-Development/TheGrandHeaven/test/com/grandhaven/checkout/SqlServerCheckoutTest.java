package com.grandhaven.checkout;

import com.grandhaven.dao.impl.*;
import com.grandhaven.dto.request.PaymentRequest;
import com.grandhaven.dto.request.ReviewRequest;
import com.grandhaven.dto.request.ReconcilePaymentRequest;
import com.grandhaven.constant.ReconciliationOutcome;
import com.grandhaven.service.impl.CheckoutServiceImpl;
import com.grandhaven.service.impl.ReviewServiceImpl;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.JdbcConnectionProvider;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.*;
import java.util.UUID;
import java.math.BigDecimal;

/**
 * Real SQL Server fixture. Every fixture row and audit write is rolled back at exit.
 * Service commits are intercepted so no test business data is persisted.
 * Layer: Test. Module: 5. UC: UC21, UC22, UC23. BR: BR-02, BR-03, BR-07.
 * @author Module 5 Team
 */
public final class SqlServerCheckoutTest {
    private static int scalar(Connection c,String sql,Object... args) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement(sql)) {
            for(int i=0;i<args.length;i++) ps.setObject(i+1,args[i]);
            try(ResultSet rs=ps.executeQuery()) { if(!rs.next()) throw new SQLException("Missing fixture prerequisites"); return rs.getInt(1); }
        }
    }
    private static void update(Connection c,String sql,Object... args) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement(sql)) { for(int i=0;i<args.length;i++) ps.setObject(i+1,args[i]); ps.executeUpdate(); }
    }
    private static int insert(Connection c,String sql,Object... args) throws SQLException {
        try(PreparedStatement ps=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            for(int i=0;i<args.length;i++) ps.setObject(i+1,args[i]); ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()) { if(!rs.next()) throw new SQLException("Missing fixture key"); return rs.getInt(1); }
        }
    }
    private static void check(boolean condition,String name) { if(!condition) throw new AssertionError(name); System.out.println("PASS SQL "+name); }
    public static void main(String[] args) throws Exception {
        DriverManager.setLoginTimeout(4);
        try(Connection real=DbContext.getConnection()) {
            real.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE); real.setAutoCommit(false);
            try {
                AnalyticsDaoImpl analytics=new AnalyticsDaoImpl();
                java.time.LocalDate monthStart=java.time.LocalDate.of(2026,10,1),monthEnd=java.time.LocalDate.of(2026,10,31);
                BigDecimal revenueBefore=analytics.findRevenue(real,monthStart,monthEnd).getTotalRevenue();
                int actor=scalar(real,"SELECT TOP 1 ar.account_id FROM account_role ar JOIN [role] r ON r.role_id=ar.role_id JOIN account a ON a.account_id=ar.account_id WHERE r.role_name=N'Receptionist' AND a.is_active=1");
                int pack=scalar(real,"SELECT TOP 1 package_id FROM retreat_package");
                int category=scalar(real,"SELECT TOP 1 villa_category_id FROM villa_category");
                String suffix=UUID.randomUUID().toString().substring(0,8);
                int guest=insert(real,"INSERT INTO account(full_name,email,account_type,is_verified,is_active) VALUES(?,?,N'Guest',1,1)","M5 regression fixture","m5-"+suffix+"@example.invalid");
                update(real,"INSERT INTO account_role(account_id,role_id) SELECT ?,role_id FROM [role] WHERE role_name=N'Guest'",guest);
                int gp=insert(real,"INSERT INTO guest_profile(account_id) VALUES(?)",guest);
                int villa=insert(real,"INSERT INTO villa(villa_category_id,villa_number,front_desk_status,housekeeping_status) VALUES(?,?,N'Occupied',N'Clean')",category,"M5TEST-"+suffix);
                int booking=insert(real,"INSERT INTO booking(guest_profile_id,package_id,check_in_date,check_out_date,booking_status,total_cost,deposit_amount,deposit_paid) VALUES(?,?,CAST(SYSDATETIME() AS date),DATEADD(day,1,CAST(SYSDATETIME() AS date)),N'Checked-In',100,40,1)",gp,pack);
                int room=insert(real,"INSERT INTO room_booking(booking_id,villa_category_id,villa_id,status,check_in_actual) VALUES(?,?,?,N'Checked-In',SYSDATETIME())",booking,category,villa);
                int folio=insert(real,"INSERT INTO folio(room_booking_id,total_package_cost,total_extra_spa,total_extra_fb,total_minibar,total_laundry,deposit_paid,balance_due,folio_status) VALUES(?,100,0,0,0,0,40,60,N'Open')",room);
                update(real,"INSERT INTO folio_line_item(folio_id,charge_type,description,amount,charge_date,source_module) VALUES(?,N'Package',N'M5 test fixture',100,SYSDATETIME(),N'M2')",folio);
                update(real,"INSERT INTO payment(folio_id,payment_type,amount,payment_method,payment_status,paid_at) VALUES(?,N'Deposit',40,N'Cash',N'Completed',SYSDATETIME())",folio);
                JdbcConnectionProvider provider=()-> {
                    Savepoint savepoint=real.setSavepoint();
                    return (Connection)Proxy.newProxyInstance(Connection.class.getClassLoader(),new Class<?>[]{Connection.class},(o,m,a)-> {
                        switch(m.getName()) {
                            case "close": case "commit": case "setTransactionIsolation": case "setAutoCommit": return null;
                            case "rollback": real.rollback(savepoint); return null;
                            default:
                                try { return m.invoke(real,a); } catch(InvocationTargetException e) { throw e.getCause(); }
                        }
                    });
                };
                CheckoutServiceImpl service=new CheckoutServiceImpl(new FolioDaoImpl(),new FolioLineItemDaoImpl(),new PaymentDaoImpl(),new BookingDaoImpl(),new RoomBookingDaoImpl(),new VillaDaoImpl(),new CheckoutDaoImpl(),provider);
                Savepoint beforeReconciliation=real.setSavepoint();
                service.finalizeInvoice(room,actor);
                String gatewayReference="M5-RECON-"+suffix;
                update(real,"INSERT INTO payment(folio_id,payment_type,amount,payment_method,payment_status,gateway_ref) VALUES(?,N'Final Settlement',60,N'VNPay',N'Pending',?)",folio,gatewayReference);
                ReconcilePaymentRequest reconciliation=new ReconcilePaymentRequest();
                reconciliation.setAccountId(actor); reconciliation.setRoomBookingId(room); reconciliation.setGatewayReference(gatewayReference);
                reconciliation.setOutcome(ReconciliationOutcome.RECEIVED); reconciliation.setConfirmedAmount(new BigDecimal("60"));
                reconciliation.setEvidenceReference("BANK-TEST-"+suffix); reconciliation.setBankVerified(true);
                AuditLogDaoImpl rejectedAudit=new AuditLogDaoImpl() {
                    @Override public void insert(Connection connection,com.grandhaven.model.AuditLog log) throws SQLException { throw new SQLException("Injected reconciliation audit failure"); }
                };
                CheckoutServiceImpl auditFailure=new CheckoutServiceImpl(new FolioDaoImpl(),new FolioLineItemDaoImpl(),new PaymentDaoImpl(),new BookingDaoImpl(),new RoomBookingDaoImpl(),new VillaDaoImpl(),new CheckoutDaoImpl(),provider,rejectedAudit);
                try { auditFailure.reconcilePayment(reconciliation); throw new AssertionError("Missing audit accepted"); } catch(SQLException expected) { }
                check(scalar(real,"SELECT COUNT(*) FROM payment WHERE gateway_ref=? AND payment_status=N'Pending'",gatewayReference)==1 && scalar(real,"SELECT COUNT(*) FROM folio WHERE folio_id=? AND folio_status=N'Finalized'",folio)==1,"reconciliation audit failure rolls back payment and invoice");
                reconciliation.setAccountId(guest);
                try { service.reconcilePayment(reconciliation); throw new AssertionError("Guest reconciliation accepted"); } catch(SecurityException expected) { }
                reconciliation.setAccountId(actor);
                update(real,"INSERT INTO folio_line_item(folio_id,charge_type,description,amount,charge_date,source_module) VALUES(?,N'Spa',N'Late reconciliation charge',10,SYSDATETIME(),N'M3')",folio);
                service.reconcilePayment(reconciliation);
                check(scalar(real,"SELECT COUNT(*) FROM payment WHERE gateway_ref=? AND payment_status=N'Completed' AND paid_at IS NOT NULL",gatewayReference)==1,"bank-verified capture recorded as completed");
                check(service.generateConsolidatedInvoice(room,actor).getBalanceDue().compareTo(new BigDecimal("10"))==0,"reconciled funds reduce late-charge balance");
                try { service.reconcilePayment(reconciliation); throw new AssertionError("Repeated reconciliation accepted"); } catch(IllegalStateException expected) { }
                check(scalar(real,"SELECT COUNT(*) FROM audit_log WHERE details LIKE ?","UC22 reconciliation; gateway="+gatewayReference+";%")==1,"reconciliation audited exactly once");
                service.finalizeInvoice(room,actor);
                PaymentRequest difference=new PaymentRequest(); difference.setAccountId(actor); difference.setFolioId(folio); difference.setAmount(new BigDecimal("10")); difference.setPaymentMethod("Cash");
                service.processFinalPaymentAndCheckout(difference,room);
                check(service.generateConsolidatedInvoice(room,actor).getBalanceDue().signum()==0,"reconciled invoice settles only remaining difference");
                real.rollback(beforeReconciliation);
                Savepoint beforeUncaptured=real.setSavepoint();
                service.finalizeInvoice(room,actor);
                update(real,"INSERT INTO payment(folio_id,payment_type,amount,payment_method,payment_status,gateway_ref) VALUES(?,N'Final Settlement',60,N'VNPay',N'Pending',?)",folio,gatewayReference);
                reconciliation.setOutcome(ReconciliationOutcome.NOT_RECEIVED); reconciliation.setConfirmedAmount(BigDecimal.ZERO);
                service.reconcilePayment(reconciliation);
                check(scalar(real,"SELECT COUNT(*) FROM payment WHERE gateway_ref=? AND payment_status=N'Failed'",gatewayReference)==1,"bank-confirmed uncaptured attempt releases payment lock");
                service.finalizeInvoice(room,actor);
                real.rollback(beforeUncaptured);
                service.generateConsolidatedInvoice(room,actor);
                check(scalar(real,"SELECT COUNT(*) FROM folio WHERE folio_id=? AND folio_status=N'Open'",folio)==1,"view preserves Open");
                service.finalizeInvoice(room,actor);
                PaymentRequest p=new PaymentRequest(); p.setAccountId(actor); p.setFolioId(folio); p.setPaymentMethod("Cash"); p.setAmount(BigDecimal.ONE);
                try { service.processFinalPaymentAndCheckout(p,room); throw new AssertionError("Accepted short payment"); } catch(IllegalArgumentException expected) { }
                check(scalar(real,"SELECT COUNT(*) FROM payment WHERE folio_id=?",folio)==1,"tampered amount writes no payment");
                p.setAmount(new BigDecimal("60"));
                VillaDaoImpl failingVilla=new VillaDaoImpl() {
                    @Override public void updateStatusForCheckout(Connection c,int id) throws SQLException { super.updateStatusForCheckout(c,id); throw new SQLException("Injected failure after villa update"); }
                };
                CheckoutServiceImpl failing=new CheckoutServiceImpl(new FolioDaoImpl(),new FolioLineItemDaoImpl(),new PaymentDaoImpl(),new BookingDaoImpl(),new RoomBookingDaoImpl(),failingVilla,new CheckoutDaoImpl(),provider);
                try { failing.processFinalPaymentAndCheckout(p,room); throw new AssertionError("Expected injected failure"); } catch(SQLException expected) { }
                check(scalar(real,"SELECT COUNT(*) FROM payment WHERE folio_id=?",folio)==1 && scalar(real,"SELECT COUNT(*) FROM folio WHERE folio_id=? AND folio_status=N'Finalized'",folio)==1,"rollback removes final payment and restores folio");
                check(scalar(real,"SELECT COUNT(*) FROM villa WHERE villa_id=? AND front_desk_status=N'Occupied' AND housekeeping_status=N'Clean'",villa)==1,"rollback restores both villa statuses");
                check(scalar(real,"SELECT loyalty_points FROM guest_profile WHERE guest_profile_id=?",gp)==0,"rollback restores loyalty points");
                service.processFinalPaymentAndCheckout(p,room);
                check(scalar(real,"SELECT COUNT(*) FROM villa WHERE villa_id=? AND front_desk_status=N'Vacant' AND housekeeping_status=N'Dirty'",villa)==1,"settlement sets Vacant and Dirty");
                check(scalar(real,"SELECT COUNT(*) FROM booking WHERE booking_id=? AND booking_status=N'Checked-Out'",booking)==1,"last room checks out booking");
                int awardedPoints=Integer.parseInt(System.getenv("GH_LOYALTY_POINTS_PER_STAY"));
                check(scalar(real,"SELECT loyalty_points FROM guest_profile WHERE guest_profile_id=?",gp)==awardedPoints,"last-room checkout awards configured loyalty points");
                check(service.generateConsolidatedInvoice(room,actor).getBalanceDue().signum()==0,"Paid receipt remains zero");
                try { service.processFinalPaymentAndCheckout(p,room); throw new AssertionError("Duplicate accepted"); } catch(IllegalStateException expected) { }
                check(scalar(real,"SELECT loyalty_points FROM guest_profile WHERE guest_profile_id=?",gp)==awardedPoints,"duplicate checkout does not award loyalty twice");
                check(scalar(real,"SELECT COUNT(*) FROM payment WHERE folio_id=?",folio)==2,"duplicate POST creates no additional payment");
                update(real,"UPDATE room_booking SET check_in_actual=?,check_out_actual=? WHERE room_booking_id=?",
                        java.time.LocalDateTime.of(2026,9,28,14,0),java.time.LocalDateTime.of(2026,10,4,11,0),room);
                var metrics=analytics.findMonthlyMetrics(real,2026,10);
                var villaMetric=metrics.getVillaOccupancyList().stream().filter(v->v.getVillaId()==villa).findFirst().orElseThrow();
                check(villaMetric.getOccupiedDays()==3 && villaMetric.getTotalDays()==31,"cross-month stay counts three October nights");
                check(analytics.findRevenue(real,monthStart,monthEnd).getTotalRevenue().compareTo(revenueBefore.add(new BigDecimal("100")))==0,"revenue includes only paid snapshot in selected dates");
                int therapist=insert(real,"INSERT INTO account(full_name,email,account_type,is_verified,is_active) VALUES(?,?,N'Staff',1,1)","M5 therapist fixture","m5-therapist-"+suffix+"@example.invalid");
                update(real,"INSERT INTO account_role(account_id,role_id) SELECT ?,role_id FROM [role] WHERE role_name=N'Spa Therapist'",therapist);
                int spa=scalar(real,"SELECT TOP 1 spa_service_id FROM spa_service");
                int treatmentRoom=scalar(real,"SELECT TOP 1 treatment_room_id FROM treatment_room");
                java.time.LocalDate workDate=java.time.LocalDate.of(2026,10,2);
                update(real,"INSERT INTO therapist_schedule(therapist_account_id,work_date,start_time,end_time,is_available) VALUES(?,?,?,?,1)",therapist,workDate,workDate.atTime(9,0),workDate.atTime(17,0));
                update(real,"INSERT INTO spa_session(room_booking_id,spa_service_id,therapist_account_id,treatment_room_id,session_date,start_time,end_time,session_status,is_extra,completed_at) VALUES(?,?,?,?,?,?,?,N'Completed',0,?)",room,spa,therapist,treatmentRoom,workDate,workDate.atTime(9,0),workDate.atTime(15,0),workDate.atTime(15,0));
                var therapistMetric=analytics.findMonthlyMetrics(real,2026,10).getTherapistUtilizationList().stream().filter(t->t.getTherapistAccountId()==therapist).findFirst().orElseThrow();
                check(therapistMetric.getCompletedMinutes()==360 && therapistMetric.getAvailableMinutes()==480,"therapist metrics use completed minutes over scheduled minutes");
                ReviewServiceImpl reviews=new ReviewServiceImpl(new ReviewDaoImpl(),new CheckoutDaoImpl(),new AuditLogDaoImpl(),provider);
                ReviewRequest review=new ReviewRequest(0,booking,5,"Very good service at the resort"); review.setAccountId(guest);
                update(real,"UPDATE room_booking SET check_out_actual=DATEADD(day,-35,SYSDATETIME()) WHERE room_booking_id=?",room);
                try { reviews.submitReview(review); throw new AssertionError("Expired review accepted"); } catch(IllegalStateException expected) { }
                check(scalar(real,"SELECT COUNT(*) FROM review WHERE booking_id=?",booking)==0,"review after 30 days rejected");
                update(real,"UPDATE room_booking SET check_out_actual=DATEADD(minute,-1,SYSDATETIME()) WHERE room_booking_id=?",room);
                review.setAccountId(actor);
                try { reviews.submitReview(review); throw new AssertionError("Foreign review accepted"); } catch(SecurityException expected) { }
                review.setAccountId(guest); reviews.submitReview(review);
                check(reviews.getReviewByBookingId(booking,guest).getStarRating()==5,"guest review uses authenticated booking owner");
                try { reviews.submitReview(review); throw new AssertionError("Duplicate review accepted"); } catch(IllegalStateException expected) { }
                check(scalar(real,"SELECT COUNT(*) FROM review WHERE booking_id=?",booking)==1,"duplicate review rejected");
                System.out.println("PASS: real transaction fixture verified; rolling back all test rows and audit writes.");
            } finally { real.rollback(); }
        }
    }
}
