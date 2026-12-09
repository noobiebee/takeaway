package com.example.takeaway.config;

import com.example.takeaway.mapper.MerchantMapperMarker;
import com.example.takeaway.mapper.UserMapperMarker;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.annotation.MapperScans;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

/**
 * 双数据源配置：商户端读取 takeaway_merchant，用户端读取 takeaway_user。
 * 两边的 Mapper 分开扫描，各自使用自己的 SqlSessionFactory。
 */
@Configuration
@MapperScans({
        @MapperScan(basePackages = "com.example.takeaway.mapper",
                markerInterface = MerchantMapperMarker.class,
                sqlSessionFactoryRef = "merchantSqlSessionFactory"),
        @MapperScan(basePackages = "com.example.takeaway.mapper",
                markerInterface = UserMapperMarker.class,
                sqlSessionFactoryRef = "userSqlSessionFactory")
})
public class DataSourceConfig {

    @Bean(name = "merchantDataSource")
    public DataSource merchantDataSource(
            @Value("${app.datasource.merchant.url}") String url,
            @Value("${app.datasource.merchant.username}") String username,
            @Value("${app.datasource.merchant.password}") String password,
            @Value("${app.datasource.merchant.driver-class-name}") String driverClassName) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName(driverClassName);
        return dataSource;
    }

    @Bean(name = "merchantSqlSessionFactory")
    public SqlSessionFactory merchantSqlSessionFactory(
            @Qualifier("merchantDataSource") DataSource dataSource) throws Exception {
        return buildSqlSessionFactory(
                dataSource,
                "com.example.takeaway.pojo",
                "classpath:mapper/MerchantMapper.xml",
                "classpath:mapper/MerchantDishMapper.xml");
    }

    @Bean(name = "userDataSource")
    @Primary
    public DataSource userDataSource(
            @Value("${app.datasource.user.url}") String url,
            @Value("${app.datasource.user.username}") String username,
            @Value("${app.datasource.user.password}") String password,
            @Value("${app.datasource.user.driver-class-name}") String driverClassName) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName(driverClassName);
        return dataSource;
    }

    @Bean(name = "userSqlSessionFactory")
    @Primary
    public SqlSessionFactory userSqlSessionFactory(
            @Qualifier("userDataSource") DataSource dataSource) throws Exception {
        return buildSqlSessionFactory(
                dataSource,
                "com.example.takeaway.pojo",
                "classpath:mapper/UserMapper.xml",
                "classpath:mapper/DishMapper.xml",
                "classpath:mapper/OrderMapper.xml");
    }

    /**
     * 两个数据源只差数据库和 Mapper 文件，统一在这里构建
     */
    private SqlSessionFactory buildSqlSessionFactory(
            DataSource dataSource,
            String typeAliasesPackage,
            String... mapperLocations) throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        factoryBean.setTypeAliasesPackage(typeAliasesPackage);

        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = new Resource[mapperLocations.length];
        for (int i = 0; i < mapperLocations.length; i++) {
            resources[i] = resolver.getResource(mapperLocations[i]);
        }
        factoryBean.setMapperLocations(resources);

        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        configuration.setMapUnderscoreToCamelCase(true);
        factoryBean.setConfiguration(configuration);

        return factoryBean.getObject();
    }
}
