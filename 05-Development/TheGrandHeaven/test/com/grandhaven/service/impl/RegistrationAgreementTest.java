package com.grandhaven.service.impl;

import com.grandhaven.dao.AccountDao;
import com.grandhaven.dto.request.RegisterRequest;
import java.lang.reflect.Proxy;

/** Layer: Test. Module: 1. UC: UC01. BR: BR-04.
 * @author TheGrandHaven Team
 */
public class RegistrationAgreementTest {
    public static void main(String[] args) throws Exception {
        AccountDao dao = (AccountDao) Proxy.newProxyInstance(AccountDao.class.getClassLoader(),
                new Class<?>[]{AccountDao.class}, (p, m, v) -> { throw new AssertionError("Must not access database"); });
        AuthServiceImpl service = new AuthServiceImpl(dao);
        for (boolean[] choices : new boolean[][]{{false,false},{true,false},{false,true},{true,true}}) {
            RegisterRequest request = new RegisterRequest();
            request.setTermsAccepted(choices[0]); request.setPrivacyAccepted(choices[1]);
            try { service.register(request); throw new AssertionError("Expected validation error"); }
            catch (IllegalArgumentException ex) {
                String expected = choices[0] && choices[1] ? "Email is required." :
                        "Please accept the Terms and Conditions and Privacy Policy to register.";
                if (!expected.equals(ex.getMessage())) throw new AssertionError(ex.getMessage());
            }
        }
        System.out.println("Registration agreement: 4 checks passed; no database writes");
    }
}
