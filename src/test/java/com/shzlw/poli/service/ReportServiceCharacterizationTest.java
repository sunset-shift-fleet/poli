package com.shzlw.poli.service;

import com.shzlw.poli.dao.ReportDao;
import com.shzlw.poli.model.Report;
import com.shzlw.poli.model.User;
import com.shzlw.poli.util.Constants;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

public class ReportServiceCharacterizationTest {

    @Test
    public void testViewerAdminCacheAndNull() {
        ReportDao dao = Mockito.mock(ReportDao.class);
        ReportService s = new ReportService();
        ReflectionTestUtils.setField(s, "reportDao", dao);
        List<Report> viewerReports = Arrays.asList(new Report());
        List<Report> all = Arrays.asList(new Report(), new Report());
        Mockito.when(dao.findByViewer(910001L)).thenReturn(viewerReports);
        Mockito.when(dao.findAll()).thenReturn(all);

        User viewer = new User();
        viewer.setId(910001L);
        viewer.setSysRole(Constants.SYS_ROLE_VIEWER);
        User admin = new User();
        admin.setId(910002L);
        admin.setSysRole(Constants.SYS_ROLE_ADMIN);

        Assert.assertSame(viewerReports, s.getReportsByUser(viewer));
        Assert.assertSame(viewerReports, s.getReportsByUser(viewer));
        Mockito.verify(dao, Mockito.times(1)).findByViewer(910001L);
        Assert.assertSame(all, s.getReportsByUser(admin));

        s.invalidateCache(910001L);
        s.getReportsByUser(viewer);
        Mockito.verify(dao, Mockito.times(2)).findByViewer(910001L);
        s.invalidateCache(910002L);

        Assert.assertTrue(s.getReportsByUser(null).isEmpty());
    }
}
