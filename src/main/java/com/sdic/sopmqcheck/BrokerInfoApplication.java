package com.sdic.sopmqcheck;

import com.sdic.sopmqcheck.config.BrokerInfoProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(BrokerInfoProperties.class)
public class BrokerInfoApplication {

    public static void main(String[] args) {
        if (HelpPrinter.isHelpRequested(args)) {
            HelpPrinter.print();
            return;
        }
        System.err.println("正在连接 RocketMQ NameServer 获取 Broker 信息...");
        System.exit(SpringApplication.exit(SpringApplication.run(BrokerInfoApplication.class, args)));
    }
}
