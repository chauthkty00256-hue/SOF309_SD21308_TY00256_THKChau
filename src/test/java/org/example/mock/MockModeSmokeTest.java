package org.example.mock;

import org.example.dao.CheckInDAO;
import org.example.dao.impl.CoSoDAOImpl;
import org.example.dao.impl.CustomerBranchDAOImpl;
import org.example.dao.impl.GhepKeoDAOImpl;
import org.example.dao.impl.HoaDonDAOImpl;
import org.example.dao.impl.KhuyenMaiDAOImpl;
import org.example.dao.impl.LichDatSanDAOImpl;
import org.example.dao.impl.SanDAOImpl;
import org.example.dao.impl.SanPhamDichVuDAOImpl;
import org.example.dao.impl.TaiKhoanDAOImpl;
import org.example.model.CoSo;
import org.example.model.Lichdatsan;
import org.example.model.San;
import org.example.model.SanPham_DichVu;
import org.example.model.TaiKhoan;
import org.example.service.customer.PublicProductSearchService;
import org.example.util.DBUtil;
import org.example.util.JPAUtil;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class MockModeSmokeTest {

    @Test
    void verifyMockDatabaseAndCrudOperations() throws Exception {
        System.setProperty("vsport.mock.mode", "true");

        assertTrue(DBUtil.isMockMode(), "Mock mode should be active");
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(?) AND name = ?")) {
            ps.setString(1, "dbo.HoaDon");
            ps.setString(2, "GhiChu");
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "sys.columns translation should find GhiChu on HoaDon");
            }
        }

        // JSON file generated
        assertTrue(Files.exists(MockConfig.getMockDataFilePath()), "Mock JSON file should exist");

        // Login via TaiKhoanDAOImpl (JPA + BCrypt)
        TaiKhoanDAOImpl taiKhoanDAO = new TaiKhoanDAOImpl();
        TaiKhoan customer = taiKhoanDAO.dangNhapKhachHang("khach1", "123456");
        assertNotNull(customer, "Demo customer login should succeed");
        assertEquals(3, customer.getRoleId());

        TaiKhoan manager = taiKhoanDAO.dangNhapKhachHang("manager1@vsport.vn", "123456");
        assertNotNull(manager, "Demo manager login should succeed");
        assertEquals(2, manager.getRoleId());

        // Search facilities (JPQL)
        CoSoDAOImpl coSoDAO = new CoSoDAOImpl();
        List<CoSo> facilities = coSoDAO.searchCoSo("", null);
        assertFalse(facilities.isEmpty(), "Should return seeded facilities");

        // Native SQL in CheckInDAO (CONVERT 108, CAST DATE+TIME, DATEDIFF)
        CheckInDAO checkInDAO = new CheckInDAO();
        List<San> branchCourts = checkInDAO.getDanhSachSan(1);
        assertFalse(branchCourts.isEmpty(), "CheckInDAO.getDanhSachSan should work cleanly");

        // Native SQL in CustomerBranchDAOImpl (DATEADD, GETUTCDATE, N'...')
        CustomerBranchDAOImpl branchDAO = new CustomerBranchDAOImpl();
        assertNotNull(branchDAO.getTopCustomers(1, true, 5));
        assertNotNull(branchDAO.getBranchReviews(1));
        assertNotNull(branchDAO.getRiskBookings(1));

        // Products CRUD (Create, Read, Update, SoftDelete)
        SanPhamDichVuDAOImpl spDao = new SanPhamDichVuDAOImpl();
        List<SanPham_DichVu> beforeProducts = spDao.findByCoSo(1);
        assertFalse(beforeProducts.isEmpty());

        SanPham_DichVu created = new SanPham_DichVu();
        created.setDanhMucID(1);
        created.setCoSoID(1);
        created.setTenSanPham("Nước tăng lực Mock Test");
        created.setDonGia(25000);
        created.setDonViTinh("Lon");
        created.setSoLuongTon(50);
        created.setTrangThai("Đang kinh doanh");
        created.setSkuCode("TEST-MOCK-01");
        assertTrue(spDao.insert(created), "Insert product should succeed");
        assertTrue(created.getSanPhamID() > 0, "Generated SanPhamID should be > 0");

        created.setDonGia(30000);
        assertTrue(spDao.update(created), "Update product should succeed");
        SanPham_DichVu reloaded = spDao.findById(created.getSanPhamID());
        assertEquals(30000, reloaded.getDonGia());

        assertTrue(spDao.softDelete(created.getSanPhamID(), 2), "Soft delete product should succeed");

        // Public product search
        PublicProductSearchService pps = new PublicProductSearchService();
        PublicProductSearchService.SearchFilter sf = new PublicProductSearchService.SearchFilter();
        List<Map<String, Object>> publicProducts = pps.search(sf);
        assertFalse(publicProducts.isEmpty(), "Public product search should return items");

        // Bookings, Invoices, Promotions, Matchmaking
        LichDatSanDAOImpl lichDao = new LichDatSanDAOImpl();
        List<Lichdatsan> bookings = lichDao.getLichByAccountId(customer.getAccountId());
        assertFalse(bookings.isEmpty());

        HoaDonDAOImpl hdDao = new HoaDonDAOImpl();
        assertNotNull(hdDao.getRecentInvoicesByCoSo(1, 5));

        KhuyenMaiDAOImpl kmDao = new KhuyenMaiDAOImpl();
        assertFalse(kmDao.findByCoSoId(1).isEmpty());

        GhepKeoDAOImpl gkDao = new GhepKeoDAOImpl();
        assertNotNull(gkDao.listOpenMatches(null, null, null, null));

        // Cleanup JPA factory check
        assertNotNull(JPAUtil.getEntityManager());
    }

    public static void main(String[] args) throws Exception {
        new MockModeSmokeTest().verifyMockDatabaseAndCrudOperations();
        System.out.println("MOCK_SMOKE_TEST_PASSED");
    }
}
