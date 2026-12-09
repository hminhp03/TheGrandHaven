package com.grandhaven.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** Ảnh món Admin đặt phải thắng ảnh mặc định; đường dẫn lạ bị bỏ. */
class DishImagesTest {

    @Test
    void noOverrideUsesDefaultIllustration() {
        assertEquals("images/fnb/dishes/charred-pumpkin-bowl.svg", DishImages.image(null, "Charred pumpkin bowl"));
        assertEquals("images/fnb/dishes/charred-pumpkin-bowl.svg", DishImages.image(Map.of(), "charred-pumpkin-bowl"));
    }

    @Test
    void adminImageWinsForNameAndSlug() {
        Map<String, String> m = Map.of("prawn-green-curry", "images/uploads/curry-new.png");
        assertEquals("images/uploads/curry-new.png", DishImages.image(m, "Prawn green curry"));
        assertEquals("images/uploads/curry-new.png", DishImages.image(m, "prawn-green-curry"));
    }

    @Test
    void unsafePathsAreRejected() {
        assertNull(DishImages.safe("http://evil/x.png"));
        assertNull(DishImages.safe("../secret.png"));
        assertNull(DishImages.safe("uploads/x.png"));
        assertNull(DishImages.safe("images/a\"onerror=1.png"));
        assertEquals("images/uploads/x.png", DishImages.safe("/images/uploads/x.png"));
    }

    @Test
    void unsafeOverrideFallsBackToDefault() {
        Map<String, String> m = Map.of("cacao-banana", "http://evil/x.png");
        assertEquals("images/fnb/dishes/cacao-banana.svg", DishImages.image(m, "Cacao & banana"));
    }
}
