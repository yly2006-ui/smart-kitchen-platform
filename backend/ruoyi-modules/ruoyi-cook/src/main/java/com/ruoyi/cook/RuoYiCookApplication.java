package com.ruoyi.cook;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import com.ruoyi.common.security.annotation.EnableCustomConfig;
import com.ruoyi.common.security.annotation.EnableRyFeignClients;

/**
 * 码上智厨业务模块
 */
@EnableScheduling
@EnableCustomConfig
@EnableRyFeignClients
@MapperScan({
        "com.ruoyi.cook.auth.mapper",
        "com.ruoyi.cook.user.mapper",
        "com.ruoyi.cook.recipe.mapper",
        "com.ruoyi.cook.community.mapper",
        "com.ruoyi.cook.interaction.mapper",
        "com.ruoyi.cook.checkin.mapper",
        "com.ruoyi.cook.message.mapper",
        "com.ruoyi.cook.media.mapper",
        "com.ruoyi.cook.group.mapper",
        "com.ruoyi.cook.operation.mapper",
        "com.ruoyi.cook.ai.mapper",
        "com.ruoyi.cook.audit.mapper"
})
@SpringBootApplication(excludeName = {
        "org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchHealthContributorAutoConfiguration",
        // 本地未启动 Elasticsearch 时跳过 Spring AI 向量库自动配置，避免启动中断；
        // 业务侧 AiKnowledgeServiceImpl 已用 ObjectProvider<VectorStore> 容错（取不到走降级）
        "org.springframework.ai.vectorstore.elasticsearch.autoconfigure.ElasticsearchVectorStoreAutoConfiguration"
})
public class RuoYiCookApplication
{
    public static void main(String[] args)
    {
        SpringApplication.run(RuoYiCookApplication.class, args);
        System.out.println("RuoYi-Cook started successfully.");
    }
}
