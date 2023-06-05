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
 * 能源子系统energydata数据库数据源配置
 * @Author LianYanFei
 * @Date 下午1:51 2022/8/25
 **/
@Configuration
@EnableTransactionManagement
@MapperScan(basePackages = "com.wanda.epc.mapper.energy", sqlSessionTemplateRef = "energySqlSessionTemplate")
public class EnergyDataSourceConfig {

    @Bean(name = "energyDataSource")
    @ConfigurationProperties(prefix = "db.energy")
    public DataSource energyDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean(name = "energySqlSessionFactory")
    public SqlSessionFactory energySqlSessionFactory(@Qualifier("energyDataSource") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setTypeAliasesPackage("com.wanda.epc.entity.energy");
        sqlSessionFactoryBean.setPlugins(new Interceptor[]{mybatisSqlInterceptor()});
        sqlSessionFactoryBean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath*:mapper/energy/*.xml"));
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "energyTransactionManager")
    public DataSourceTransactionManager energyTransactionManager(@Qualifier("energyDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean(name = "energySqlSessionTemplate")
    public SqlSessionTemplate energySqlSessionTemplate(@Qualifier("energySqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean(name = "energySqlInterceptor")
    public MybatisSqlInterceptor mybatisSqlInterceptor() {
        MybatisSqlInterceptor mybatisSqlInterceptor = new MybatisSqlInterceptor();
        Properties properties = new Properties();
        mybatisSqlInterceptor.setProperties(properties);
        return mybatisSqlInterceptor;
    }
}
