# sdic-sop-mq-check

轻量 Spring Boot 命令行工具，通过 NameServer 地址连接 RocketMQ 集群，获取并打印 Broker 信息，包含组件端口速查表与集群内 Broker 列表。

## 构建

```bash
mvn -q -DskipTests package
```

构建产物：

```text
target/sdic-sop-mq-check.jar
```

查看帮助：

```bash
java -jar target/sdic-sop-mq-check.jar --help
```

## 参数

| 参数 | 环境变量 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `--broker-info.name-server` | `ROCKETMQ_NAME_SERVER` | `127.0.0.1:9876` | RocketMQ NameServer 地址 |

## 输出内容

程序启动后输出两张格式化表格：

### 1. RocketMQ 组件端口速查表

| 组件 | 默认端口 | 作用 | 访问方向 |
|------|---------|------|---------|
| NameServer | 9876 | 服务注册与发现（获取 Broker 地址） | 应用 -> NameServer |
| Broker (普通) | 10911 | 消息传输核心端口（数据读写） | 应用 -> Broker |
| Broker (VIP) | 10909 | 开启 VIP 通道时使用（默认开启） | 应用 -> Broker |
| Broker (HA) | 10912 | 主备同步端口（通常仅 Broker 间） | Broker <-> Broker |

### 2. Broker 列表（实时）

从 NameServer 动态获取，包含每个 Broker 的名称、ID、角色（Master/Slave）、地址、所属集群。

## 运行示例

推荐使用 `scripts/start.sh` 在服务器上一键启动。脚本顶部集中预定义了 NameServer 地址，部署到不同服务器时直接修改顶部预设值即可；执行时也可以用环境变量临时覆盖：

```bash
chmod +x scripts/start.sh
./scripts/start.sh
```

### 连接本地 NameServer

```bash
java -jar target/sdic-sop-mq-check.jar
```

### 连接远程 NameServer

```bash
java -jar target/sdic-sop-mq-check.jar --broker-info.name-server=192.168.1.100:9876
```

### 通过环境变量指定

```bash
ROCKETMQ_NAME_SERVER=192.168.1.100:9876 java -jar target/sdic-sop-mq-check.jar
```

### 使用启动脚本

```bash
# 直接运行（使用脚本顶部的默认配置）
./scripts/start.sh

# 通过环境变量覆盖 NameServer
ROCKETMQ_NAME_SERVER=10.0.0.1:9876 ./scripts/start.sh
```
