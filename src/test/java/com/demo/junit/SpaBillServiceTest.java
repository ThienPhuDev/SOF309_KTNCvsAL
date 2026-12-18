package com.demo.junit;

import com.demo.service.SpaBillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class SpaBillServiceTest {

    private SpaBillService spaBillService;

    @BeforeEach
    void setUp() {
        spaBillService = new SpaBillService();
    }

    @ParameterizedTest
    @CsvSource({
            "200000, 1, 200000",
            "200000, 2, 360000",
            "200000, 4, 720000",
            "200000, 5, 850000",
            "200000, 20, 3400000"
    })
    @DisplayName("TC_JU_14: Tính hóa đơn theo số lượng thú cưng không có mã giảm giá (BR-SPA-02)")
    void calculateBill_GroupDiscountBoundaries_NoMemberCode(double basePrice, int petsCount, double expected) {
        assertEquals(expected, spaBillService.calculateBill(basePrice, petsCount, null));
    }

    @Test
    @DisplayName("TC_JU_15: Áp dụng mã PAW15 khi afterGroup >= 600.000 và giới hạn tối đa 300.000")
    void calculateBill_Paw15EligibleAndCap_WorksCorrectly() {
        // 300_000 * 3 = 900_000 -> group 10% -> afterGroup = 810_000 (>= 600_000) -> giảm 15% = 121_500 -> 688_500
        assertEquals(688_500, spaBillService.calculateBill(300_000, 3, "paw15"));

        // 500_000 * 6 = 3_000_000 -> group 15% -> afterGroup = 2_550_000 -> 15% = 382_500 -> cap 300_000 -> 2_250_000
        assertEquals(2_250_000, spaBillService.calculateBill(500_000, 6, "PAW15"));
    }

    @Test
    @DisplayName("TC_JU_16: Mã PAW15 khi subtotal >= 600.000 nhưng afterGroup < 600.000 không được giảm thêm (BR-SPA-03)")
    void calculateBill_Paw15AfterGroupBelow600k_ShouldNotApplyDiscount() {
        // basePrice = 300_000, petsCount = 2 -> subtotal = 600_000, group 10% -> afterGroup = 540_000 (< 600_000)
        // Theo BR-SPA-03: afterGroup < 600_000 nên KHÔNG được giảm thêm -> kết quả đúng phải là 540_000
        double actual = spaBillService.calculateBill(300_000, 2, "PAW15");
        assertEquals(540_000, actual, "Theo BR-SPA-03, phải kiểm tra ngưỡng >= 600.000 trên afterGroup chứ không phải subtotal");
    }

    @Test
    @DisplayName("TC_JU_17: Áp dụng mã VIPPET25 không yêu cầu tối thiểu và giới hạn giảm tối đa 600.000")
    void calculateBill_Vippet25_WorksAndCapsAt600k() {
        // 100_000 * 1 = 100_000 -> 25% = 25_000 -> 75_000
        assertEquals(75_000, spaBillService.calculateBill(100_000, 1, "VIPPET25"));

        // 600_000 * 5 = 3_000_000 -> afterGroup = 2_550_000 -> 25% = 637_500 -> cap 600_000 -> 1_950_000
        assertEquals(1_950_000, spaBillService.calculateBill(600_000, 5, " vippet25 "));
    }

    @Test
    @DisplayName("TC_JU_18: Đầu vào không hợp lệ (basePrice <= 0, petsCount ngoài 1..20, mã thành viên lạ)")
    void calculateBill_InvalidInputs_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> spaBillService.calculateBill(0, 1, null));
        assertThrows(IllegalArgumentException.class, () -> spaBillService.calculateBill(100_000, 0, null));
        assertThrows(IllegalArgumentException.class, () -> spaBillService.calculateBill(100_000, 21, null));
        assertThrows(IllegalArgumentException.class, () -> spaBillService.calculateBill(100_000, 2, "INVALID_CODE"));
    }
}
