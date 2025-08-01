package com.qin.switch705.service;
//实时推送，多客户订阅
import com.alibaba.fastjson.JSON;
import com.qin.switch705.domain.IOTDevice;
import com.qin.switch705.mapper.IOTDeviceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.socket.CloseStatus;
import com.alibaba.fastjson.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;


@Service//继承文本消息处理器
public class WebSocketService extends TextWebSocketHandler {
    @Autowired
    private TokenService tokenService;
    @Autowired
    private UserService userService;
    @Autowired
    private IOTDeviceService iotDeviceService;
    private final ConcurrentHashMap<String,CopyOnWriteArraySet<WebSocketSession>> deviceSessionMap=new ConcurrentHashMap<>();
    //存储设备 ID 到客户端会话集合的映射，键：设备id；值订阅设备的客户端会话
    @Autowired
    private IOTDeviceMapper deviceMapper;
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            // 1. 解析客户端发送的JSON消息
            JSONObject jsonMsg = JSON.parseObject(message.getPayload());
            String action = jsonMsg.getString("action"); // 操作类型（如"control"表示控制设备）

            // 2. 从连接路径中提取设备ID（与连接建立时的逻辑一致）
            String deviceId = extractDeviceId(session);
            if (deviceId == null) {
                sendErrorMessage(session, "设备ID不存在");
                return;
            }

            // 3. 根据操作类型处理（目前只处理控制指令）
            if ("control".equals(action)) {
                handleDeviceControl(session, deviceId, jsonMsg); // 处理控制逻辑
            } else {
                sendErrorMessage(session, "不支持的操作类型：" + action);
            }
        } catch (Exception e) {
            sendErrorMessage(session, "消息处理失败：" + e.getMessage());
        }
    }
    private void handleDeviceControl(WebSocketSession session, String deviceId, JSONObject jsonMsg) throws IOException {
        // 1. 获取当前用户ID（连接建立时已存入会话属性）
        String userId = (String) session.getAttributes().get("userId");

        // 2. 验证用户是否有控制该设备的权限（复用原控制器的权限逻辑）
        boolean hasPermission = userService.verifyControlByPhoneNumber(userId, deviceId);
        if (!hasPermission) {
            sendErrorMessage(session, "没有控制该设备的权限");
            return;
        }

        // 3. 解析控制参数（如开关状态，与原控制器的请求参数一致）
        boolean switchStatus = jsonMsg.getBooleanValue("switchStatus");

        // 4. 调用服务层执行设备控制（与原控制器的控制逻辑一致）
        boolean controlSuccess = iotDeviceService.controlDeviceSwitch(deviceId, switchStatus);

        // 5. 向当前客户端返回控制结果
        if (controlSuccess) {
            sendSuccessMessage(session, "控制成功", null);

            // 6. 向所有订阅该设备的客户端推送最新状态（核心：实时同步）
            IOTDevice updatedDevice = getDeviceByDeviceId(deviceId); // 查询更新后的设备信息
            broadcastDeviceStatus(deviceId, updatedDevice); // 广播给所有订阅者
        } else {
            sendErrorMessage(session, "控制失败，请检查设备状态");
        }
    }
    // 向单个客户端发送成功消息
    private void sendSuccessMessage(WebSocketSession session, String message, Object data) throws IOException {
        if (session.isOpen()) {
            JSONObject response = new JSONObject();
            response.put("type", "success");
            response.put("message", message);
            response.put("data", data);
            session.sendMessage(new TextMessage(response.toString()));
        }
    }

    // 向单个客户端发送错误消息
    private void sendErrorMessage(WebSocketSession session, String error) throws IOException {
        if (session.isOpen()) {
            JSONObject response = new JSONObject();
            response.put("type", "error");
            response.put("message", error);
            session.sendMessage(new TextMessage(response.toString()));
        }
    }

    // 向所有订阅该设备的客户端广播最新状态
    private void broadcastDeviceStatus(String deviceId, IOTDevice device) {
        if (device == null) return;

        // 1. 构建广播消息（设备最新状态）
        JSONObject broadcastMsg = new JSONObject();
        broadcastMsg.put("type", "status_update"); // 类型：状态更新
        broadcastMsg.put("data", device); // 设备最新数据

        // 2. 获取该设备的所有订阅会话，逐个发送
        CopyOnWriteArraySet<WebSocketSession> sessions = deviceSessionMap.get(deviceId);
        if (sessions != null) {
            for (WebSocketSession session : sessions) {
                try {
                    if (session.isOpen()) {
                        session.sendMessage(new TextMessage(broadcastMsg.toString()));
                    } else {
                        // 主动移除已关闭的会话
                        sessions.remove(session);
                    }
                } catch (IOException e) {
                    // 发送失败时移除会话（可能已断开）
                    sessions.remove(session);
                }
            }
        }
    }
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String deviceId = extractDeviceId(session);
        if (deviceId != null) {
            CopyOnWriteArraySet<WebSocketSession> sessions = deviceSessionMap.get(deviceId);
            if (sessions != null) {
                sessions.remove(session); // 移除断开的会话
                // 如果该设备没有订阅者了，可移除键节省内存
                if (sessions.isEmpty()) {
                    deviceSessionMap.remove(deviceId);
                }
            }
        }
    }


private IOTDevice getDeviceByDeviceId(String deviceId){
    return deviceMapper.selectByDeviceId(deviceId);
}
    private String extractDeviceId(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri == null) {
            return null;
        }
        String path = uri.getPath();
        // 用正则匹配路径中的设备 ID（格式：/ws/device/{deviceId}）
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("/ws/device/(\\w+)");
        java.util.regex.Matcher matcher = pattern.matcher(path);
        if (matcher.find()) {
            return matcher.group(1); // 提取匹配到的设备 ID
        }
        return null; // 匹配失败返回 null
    }
     @Override//服务器连接后自动调用
    public void afterConnectionEstablished(WebSocketSession session)throws IOException{
    String userId = (String) session.getAttributes().get("userId");
// 仅判断用户 ID 是否存在（拦截器已确保 Token 有效）
    if (userId == null || userId.isEmpty()) {
        session.close(CloseStatus.PROTOCOL_ERROR.withReason("用户身份验证失败"));
        return;
    }
    String deviceId=extractDeviceId(session);
    if(deviceId==null){
        session.close();//提取设备id为空直接关
        return;}
    CopyOnWriteArraySet<WebSocketSession> sessions = deviceSessionMap.computeIfAbsent(deviceId, k -> new CopyOnWriteArraySet<>());
    sessions.add(session);
    //把当前会话添加到对应设备id会话集合中
       IOTDevice device=getDeviceByDeviceId(deviceId);
       if(device!=null){
           String json= JSON.toJSONString(device);
           session.sendMessage(new TextMessage(json));
       }
}
}
