package com.grandhaven.service.impl;

import com.grandhaven.dao.AccountDao;
import com.grandhaven.dto.request.LoginRequest;
import com.grandhaven.model.Account;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;

/** Layer: Test. Module: 1. UC: UC01. BR: BR-02.
 * @author TheGrandHaven Team
 */
public class AuthLockoutTest {
    public static void main(String[] args) throws Exception {
        for (String email : new String[]{"lockout@example.test", "admin@thegrandhaven.com"}) {
            Account account = new Account(); account.setAccountId(1); account.setEmail(email);
            account.setFullName("Test"); account.setPasswordHash("Secret#789");
            account.setActive(true); account.setVerified(true);
            AccountDao dao = (AccountDao) Proxy.newProxyInstance(AccountDao.class.getClassLoader(),
                    new Class<?>[]{AccountDao.class}, (proxy, method, values) -> {
                        switch (method.getName()) {
                            case "findByEmailOrRoleName": return account;
                            case "getRoleName": return "Guest";
                            case "registerFailedLogin":
                                check(values[1].equals(5) && values[2].equals(15));
                                if (account.getLockedUntil() != null) account.setFailedLoginCount(0);
                                account.setFailedLoginCount(account.getFailedLoginCount() + 1);
                                account.setLockedUntil(account.getFailedLoginCount() >= 5
                                        ? LocalDateTime.now().plusMinutes(15) : null);
                                return account.getLockedUntil();
                            case "resetLoginFailures":
                                account.setFailedLoginCount(0); account.setLockedUntil(null); return true;
                            default: throw new AssertionError("Unexpected DAO call: " + method.getName());
                        }
                    });
            AuthServiceImpl service = new AuthServiceImpl(dao);
            LoginRequest request = new LoginRequest(); request.setEmail(email); request.setPassword("wrong");
            for (String wrong : new String[]{"wrong", "secret#789", "Staff@123", "wrong-again"}) {
                request.setPassword(wrong); check(deny(service, request).contains("Invalid"));
            }
            check(deny(service, request).contains("15 minute"));
            LocalDateTime originalLock = account.getLockedUntil();
            request.setPassword("Secret#789"); check(deny(service, request).contains("locked"));
            request.setPassword("wrong"); check(deny(service, request).contains("locked"));
            check(account.getLockedUntil().equals(originalLock)); check(account.getFailedLoginCount() == 5);
            account.setLockedUntil(LocalDateTime.now().minusSeconds(1));
            check(deny(service, request).contains("Invalid")); check(account.getFailedLoginCount() == 1);
            request.setPassword("Secret#789"); service.login(request);
            check(account.getFailedLoginCount() == 0 && account.getLockedUntil() == null);
            account.setPasswordHash(null); request.setPassword("anything");
            check(deny(service, request).contains("Invalid"));
            check(account.getFailedLoginCount() == 1);
            account.setPasswordHash(org.mindrot.jbcrypt.BCrypt.hashpw("Secret#789", org.mindrot.jbcrypt.BCrypt.gensalt(4)));
            request.setPassword(account.getPasswordHash());
            check(deny(service, request).contains("Invalid"));
            request.setPassword("Secret#789"); service.login(request);
        }
        System.out.println("Auth lockout: PASS (normal/demo, fifth failure, blocked correct password, expiry, reset)");
    }
    private static String deny(AuthServiceImpl service, LoginRequest request) throws Exception {
        try { service.login(request); throw new AssertionError("Login must fail"); }
        catch (SecurityException ex) { return ex.getMessage(); }
    }
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }
}
