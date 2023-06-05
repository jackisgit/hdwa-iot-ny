package com.wanda.epc.config.datasource;

import com.wanda.epc.config.MybatisSqlInterceptor;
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
 * 能源子系统originaldata数据库数据源配置
 * @Author LianYanFei
 * @Date 下午1:51 2022/8/25
 **/
@Configuration
@EnableTransactionManagement
@MapperScan(basePackages = "com.wanda.epc.mapper.original", sqlSessionTemplateRef = "originalSqlSessionTemplate")
public class OriginalDataSourceConfig {


    @Bean(name = "originalDataSource")
    @ConfigurationProperties(prefix = "db.original")
    public DataSource originalDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "originalSqlSessionFactory")
    public SqlSessionFactory originalSqlSessionFactory(@Qualifier("originalDataSource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setTypeAliasesPackage("com.wanda.epc.entity.original");
        sqlSessionFactoryBean.setPlugins(new Interceptor[]{mybatisSqlInterceptor()});
        sqlSessionFactoryBean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/original/*.xml"));
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "originalTransactionManager")
    public DataSourceTransactionManager originalTransactionManager(@Qualifier("originalDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean(name = "originalSqlSessionTemplate")
    public SqlSessionTemplate originalSqlSessionTemplate(@Qualifier("originalSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean(name = "originalSqlInterceptor")
    public MybatisSqlInterceptor mybatisSqlInterceptor() {
        MybatisSqlInterceptor mybatisSqlInterceptor = new MybatisSqlInterceptor();
        Properties properties = new Properties();
        mybatisSqlInterceptor.setProperties(properties);
        return mybatisSqlInterceptor;
    }
}
