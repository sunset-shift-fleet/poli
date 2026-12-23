package com.shzlw.poli.service;

import com.shzlw.poli.dao.JdbcDataSourceDao;
import com.shzlw.poli.model.JdbcDataSource;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringRunner;

import javax.sql.DataSource;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations="classpath:application-test.properties")
@Sql(scripts = "classpath:schema-sqlite.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class JdbcDataSourceServiceCharacterizationTest {

    @Autowired
    JdbcDataSourceService service;

    @Autowired
    JdbcDataSourceDao dao;

    @Test
    public void zeroAndUnknownIdsReturnNull() {
        Assert.assertNull(service.getDataSource(0));
        Assert.assertNull(service.getDataSource(987654));
        service.removeFromCache(987654);
    }

    @Test
    public void createsAndCachesDataSource() {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setName("svc-ds");
        ds.setConnectionUrl("jdbc:sqlite::memory:");
        ds.setDriverClassName("org.sqlite.JDBC");
        ds.setUsername("u");
        ds.setPassword("p");
        long id = dao.insert(ds);

        DataSource first = service.getDataSource(id);
        Assert.assertNotNull(first);
        Assert.assertSame(first, service.getDataSource(id));

        service.removeFromCache(id);
        DataSource second = service.getDataSource(id);
        Assert.assertNotNull(second);
        Assert.assertNotSame(first, second);
        service.removeFromCache(id);
    }
}
