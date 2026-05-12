package com.sdic.sopmqcheck;

import java.util.Arrays;

final class HelpPrinter {

    private HelpPrinter() {
    }

    static boolean isHelpRequested(String[] args) {
        return Arrays.stream(args).anyMatch(arg -> "--help".equals(arg) || "-h".equals(arg));
    }

    static void print() {
        System.out.println(String.join(System.lineSeparator(),
                "sdic-sop-mq-check 使用说明",
                "",
                "用途：",
                "  通过 NameServer 地址连接 RocketMQ 集群，获取并打印 Broker 信息，",
                "  包含组件端口速查表与集群内 Broker 列表。",
                "",
                "基本用法：",
                "  java -jar sdic-sop-mq-check.jar",
                "  java -jar sdic-sop-mq-check.jar --broker-info.name-server=10.0.0.1:9876",
                "  ROCKETMQ_NAME_SERVER=10.0.0.1:9876 ./scripts/start.sh",
                "",
                "参数：",
                "  --help, -h",
                "      查看本说明，不连接 NameServer。",
                "",
                "  --broker-info.name-server=127.0.0.1:9876",
                "      RocketMQ NameServer 地址。也可用环境变量 ROCKETMQ_NAME_SERVER。",
                "",
                "输出内容：",
                "  1. RocketMQ 组件端口速查表",
                "     - NameServer (9876)       服务注册与发现",
                "     - Broker 普通端口 (10911)  消息传输核心端口",
                "     - Broker VIP 端口 (10909)  VIP 通道（默认开启）",
                "     - Broker HA 端口 (10912)   主备同步端口",
                "  2. Broker 列表（从 NameServer 实时获取）",
                "     - Broker 名称、ID、角色（Master/Slave）、地址、所属集群",
                "",
                "示例：",
                "  # 连接本地默认 NameServer",
                "  java -jar target/sdic-sop-mq-check.jar",
                "",
                "  # 连接指定 NameServer",
                "  java -jar target/sdic-sop-mq-check.jar --broker-info.name-server=192.168.1.100:9876",
                "",
                "  # 通过环境变量指定",
                "  ROCKETMQ_NAME_SERVER=192.168.1.100:9876 java -jar target/sdic-sop-mq-check.jar",
                "",
                "  # 使用启动脚本",
                "  ./scripts/start.sh"
        ));
    }
}
