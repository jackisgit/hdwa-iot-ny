package com.wanda.epc.config;

import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * 能源子系统tenementdata数据库数据源配置
 * @Author LianYanFei
 * @Date 下午1:51 2022/8/25
 **/
@Configuration
@EnableTransactionManagement
@MapperScan(basePackages = "com.wanda.epc.mapper.tenement", sqlSessionTemplateRef = "tenementSqlSessionTemplate")
public class TenementDataSourceConfig {

    @Bean(name = "tenementDataSource")
    @ConfigurationProperties(prefix = "db.tenement")
    public DataSource tenementDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "tenementSqlSessionFactory")
    public SqlSessionFactory tenementSqlSessionFactory(@Qualifier("tenementDataSource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setTypeAliasesPackage("com.wanda.epc.entity.energydata");
        sqlSessionFactoryBean.setPlugins(new Interceptor[]{mybatisSqlInterceptor()});
        sqlSessionFactoryBean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/tenement/*.xml"));
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "tenementTransactionManager")
    public DataSourceTransactionManager tenementTransactionManager(@Qualifier("tenementDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean(name = "tenementSqlSessionTemplate")
    public SqlSessionTemplate tenementSqlSessionTemplate(@Qualifier("tenementSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean(name = "tenementSqlInterceptor")
    public MybatisSqlInterceptor mybatisSqlInterceptor() {
        MybatisSqlInterceptor mybatisSqlInterceptor = new MybatisSqlInterceptor();
        Properties properties = new Properties();
        mybatisSqlInterceptor.setProperties(properties);
        return mybatisSqlInterceptor;
    }
}
