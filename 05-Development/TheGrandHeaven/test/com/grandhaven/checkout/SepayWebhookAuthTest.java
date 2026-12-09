package com.grandhaven.checkout;

import com.grandhaven.util.SepayWebhookAuth;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Layer: Test. Module: 2. UC: UC07. BR: BR-03.
 * @author TheGrandHaven Team
 */
public class SepayWebhookAuthTest {
    public static void main(String[] args) throws Exception {
        byte[] body = "{\"id\":123,\"transferAmount\":4600}".getBytes(StandardCharsets.UTF_8);
        String secret = "test-only-secret";
        long now = 1700000000;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        mac.update((now + ".").getBytes(StandardCharsets.UTF_8));
        String signature = "sha256=" + HexFormat.of().formatHex(mac.doFinal(body));
        check(SepayWebhookAuth.verify(body, null, "" + now, signature, secret, null, now));
        check(!SepayWebhookAuth.verify("modified".getBytes(), null, "" + now, signature, secret, null, now));
        check(!SepayWebhookAuth.verify(body, null, "" + now, signature, secret, null, now + 301));
        check(!SepayWebhookAuth.verify(body, null, "" + now, signature, secret, null, now - 301));
        check(!SepayWebhookAuth.verify(body, "Apikey valid", null, null, secret, "valid", now));
        check(SepayWebhookAuth.verify(body, "Apikey valid", null, null, null, "valid", now));
        check(!SepayWebhookAuth.verify(body, "Apikey wrong", null, null, null, "valid", now));
        check(!SepayWebhookAuth.verify(body, "Apikey valid", null, null, null, null, now));
        check(!SepayWebhookAuth.verify(body, null, null, null, secret, null, now));
        System.out.println("SePay authentication: 9 checks passed");
    }
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }
}
