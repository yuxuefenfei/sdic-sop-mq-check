package com.sdic.sopmqcheck.runner;

import com.sdic.sopmqcheck.config.BrokerInfoProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.common.protocol.body.ClusterInfo;
import org.apache.rocketmq.common.protocol.route.BrokerData;
import org.apache.rocketmq.tools.admin.DefaultMQAdminExt;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class BrokerInfoRunner implements ApplicationRunner {

    private final BrokerInfoProperties properties;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        properties.validate();
        log.info("正在连接 NameServer: {}", properties.getNameServer());

        DefaultMQAdminExt admin = new DefaultMQAdminExt();
        admin.setNamesrvAddr(properties.getNameServer());

        try {
            admin.start();
            ClusterInfo clusterInfo = admin.examineBrokerClusterInfo();
            printPortReference();
            printBrokerDetail(clusterInfo);
        } finally {
            admin.shutdown();
        }
    }

    private void printPortReference() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"NameServer", "9876", "服务注册与发现（获取 Broker 地址）", "应用 -> NameServer"});
        rows.add(new String[]{"Broker (普通)", "10911", "消息传输核心端口（数据读写）", "应用 -> Broker"});
        rows.add(new String[]{"Broker (VIP)", "10909", "开启 VIP 通道时使用（默认开启）", "应用 -> Broker"});
        rows.add(new String[]{"Broker (HA)", "10912", "主备同步端口（通常仅 Broker 间，但建议保留）", "Broker <-> Broker"});

        String[] headers = {"组件", "默认端口", "作用", "访问方向"};
        printTable(headers, rows, "RocketMQ 组件端口速查表");
    }

    private void printBrokerDetail(ClusterInfo clusterInfo) {
        HashMap<String, BrokerData> brokerAddrTable = clusterInfo.getBrokerAddrTable();
        HashMap<String, Set<String>> clusterAddrTable = clusterInfo.getClusterAddrTable();

        if (brokerAddrTable == null || brokerAddrTable.isEmpty()) {
            log.info("未发现任何 Broker 信息");
            return;
        }

        List<String[]> rows = new ArrayList<>();
        for (Map.Entry<String, BrokerData> entry : brokerAddrTable.entrySet()) {
            String brokerName = entry.getKey();
            Map<Long, String> addrs = entry.getValue().getBrokerAddrs();

            for (Map.Entry<Long, String> addrEntry : addrs.entrySet()) {
                Long brokerId = addrEntry.getKey();
                String addr = addrEntry.getValue();

                String role;
                if (brokerId == 0L) {
                    role = "Master";
                } else {
                    role = "Slave (" + brokerId + ")";
                }

                String cluster = "-";
                if (clusterAddrTable != null) {
                    cluster = clusterAddrTable.entrySet().stream()
                            .filter(e -> e.getValue().contains(brokerName))
                            .map(Map.Entry::getKey)
                            .findFirst()
                            .orElse("-");
                }

                rows.add(new String[]{brokerName, String.valueOf(brokerId), role, addr, cluster});
            }
        }

        String[] headers = {"Broker 名称", "Broker ID", "角色", "地址", "所属集群"};
        printTable(headers, rows, "Broker 列表（来自 NameServer: " + properties.getNameServer() + "）");
    }

    private void printTable(String[] headers, List<String[]> rows, String title) {
        int[] colWidths = new int[headers.length];
        for (int i = 0; i < headers.length; i++) {
            colWidths[i] = headers[i].length();
        }
        for (String[] row : rows) {
            for (int i = 0; i < row.length && i < headers.length; i++) {
                colWidths[i] = Math.max(colWidths[i], row[i].length());
            }
        }

        int totalWidth = 0;
        for (int w : colWidths) {
            totalWidth += w + 3;
        }
        totalWidth += 1;

        StringBuilder sb = new StringBuilder();
        String separator = repeat("-", Math.max(totalWidth, title.length() + 2));

        sb.append(System.lineSeparator());
        sb.append("+").append(separator).append("+").append(System.lineSeparator());
        sb.append("| ").append(center(title, totalWidth - 2)).append(" |").append(System.lineSeparator());
        sb.append("+").append(separator).append("+").append(System.lineSeparator());

        // Header
        sb.append("|");
        for (int i = 0; i < headers.length; i++) {
            sb.append(" ").append(padRight(headers[i], colWidths[i])).append(" |");
        }
        sb.append(System.lineSeparator());

        // Separator
        sb.append("+");
        for (int w : colWidths) {
            sb.append(repeat("-", w + 2)).append("+");
        }
        sb.append(System.lineSeparator());

        // Rows
        for (String[] row : rows) {
            sb.append("|");
            for (int i = 0; i < headers.length; i++) {
                String val = i < row.length ? row[i] : "";
                sb.append(" ").append(padRight(val, colWidths[i])).append(" |");
            }
            sb.append(System.lineSeparator());
        }

        sb.append("+");
        for (int w : colWidths) {
            sb.append(repeat("-", w + 2)).append("+");
        }
        sb.append(System.lineSeparator());

        log.info(sb.toString());
    }

    private static String padRight(String s, int n) {
        if (s.length() >= n) return s;
        return s + repeat(" ", n - s.length());
    }

    private static String center(String s, int width) {
        if (s.length() >= width) return s;
        int left = (width - s.length()) / 2;
        int right = width - s.length() - left;
        return repeat(" ", left) + s + repeat(" ", right);
    }

    private static String repeat(String s, int n) {
        return String.valueOf(s).repeat(Math.max(0, n));
    }
}
