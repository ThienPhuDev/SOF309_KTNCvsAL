package com.demo.junit;

import com.demo.model.PetPackage;
import com.demo.repository.DataStore;
import com.demo.service.PackageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PackageServiceTest {

    private PackageService packageService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        packageService = new PackageService();
    }

    @Test
    @DisplayName("TC_JU_08: Tạo gói mới hợp lệ và chuẩn hóa mã gói uppercase")
    void create_ValidPackage_NormalizesCodeAndSaves() {
        PetPackage pkg = packageService.create("  pk-099 ", "  Tắm Thư Giãn  ", 250_000, 10, " Chó & Mèo ");
        assertNotNull(pkg);
        assertTrue(pkg.getId() > 0);
        assertEquals("PK-099", pkg.getCode());
        assertEquals("Tắm Thư Giãn", pkg.getName());
        assertEquals("Chó & Mèo", pkg.getPetType());
    }

    @Test
    @DisplayName("TC_JU_09: Tạo gói thất bại khi trùng mã (không phân biệt hoa/thường) hoặc mã sai regex")
    void create_DuplicateOrInvalidCode_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> packageService.create("pk-001", "Trùng mã", 150_000, 5, "Chó"));
        assertThrows(IllegalArgumentException.class,
                () -> packageService.create("AB", "Quá ngắn", 150_000, 5, "Chó"));
        assertThrows(IllegalArgumentException.class,
                () -> packageService.create("PK@123", "Ký tự đặc biệt", 150_000, 5, "Chó"));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1000, 20_000_001})
    @DisplayName("TC_JU_10: Kiểm tra giá trị biên basePrice không hợp lệ (<=0 hoặc > 20.000.000)")
    void create_InvalidBasePrice_ThrowsIllegalArgumentException(double invalidPrice) {
        assertThrows(IllegalArgumentException.class,
                () -> packageService.create("PK-100", "Gói Test", invalidPrice, 5, "Chó"));
    }

    @Test
    @DisplayName("TC_JU_11: Kiểm tra giá trị biên dailySlots (0 và 100 hợp lệ; -1 và 101 không hợp lệ)")
    void create_DailySlotsBoundaries_ValidatedCorrectly() {
        PetPackage zeroSlots = packageService.create("PK-101", "Gói Hết Lịch", 1, 0, "Mèo");
        assertEquals(0, zeroSlots.getDailySlots());

        PetPackage maxSlots = packageService.create("PK-102", "Gói Tối Đa", 20_000_000, 100, "Chó");
        assertEquals(100, maxSlots.getDailySlots());

        assertThrows(IllegalArgumentException.class,
                () -> packageService.create("PK-103", "Gói Âm", 100_000, -1, "Chó"));
        assertThrows(IllegalArgumentException.class,
                () -> packageService.create("PK-104", "Gói Vượt", 100_000, 101, "Chó"));
    }

    @Test
    @DisplayName("TC_JU_12: Cập nhật gói giữ nguyên mã của chính nó và chặn trùng mã gói khác")
    void update_KeepOwnCodeSucceeds_DuplicateOtherFails() {
        PetPackage updated = packageService.update(1, "pk-001", "Gói Cập Nhật", 300_000, 15, "Chó");
        assertEquals("PK-001", updated.getCode());
        assertEquals("Gói Cập Nhật", updated.getName());

        assertThrows(IllegalArgumentException.class,
                () -> packageService.update(1, "PK-002", "Trùng PK-002", 300_000, 15, "Chó"));
        assertThrows(IllegalArgumentException.class,
                () -> packageService.update(9999, "PK-999", "Không tồn tại", 300_000, 15, "Chó"));
    }

    @Test
    @DisplayName("TC_JU_13: Tìm kiếm theo từ khóa không phân biệt hoa/thường và xóa gói theo ID")
    void searchAndDelete_WorksCorrectly() {
        List<PetPackage> all = packageService.search("   ");
        assertEquals(5, all.size());

        List<PetPackage> byCode = packageService.search("pk-002");
        assertEquals(1, byCode.size());
        assertEquals("PK-002", byCode.get(0).getCode());

        packageService.delete(5);
        assertNull(packageService.findById(5));
        assertThrows(IllegalArgumentException.class, () -> packageService.delete(9999));
    }
}
