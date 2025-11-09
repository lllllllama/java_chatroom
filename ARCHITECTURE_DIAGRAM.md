# 🏗️ Java多线程网络聊天室系统架构图

## 📋 目录
1. [整体系统架构](#整体系统架构)
2. [服务器端架构](#服务器端架构)
3. [客户端架构](#客户端架构)
4. [网络通信架构](#网络通信架构)
5. [数据流架构](#数据流架构)
6. [线程模型架构](#线程模型架构)
7. [组件关系图](#组件关系图)

---

## 🌐 整体系统架构

```mermaid
graph TB
    subgraph "客户端层"
        CLI[命令行客户端<br/>SimpleChatClient]
        GUI[图形界面客户端<br/>SimpleChatGUI]
        TELNET[ telnet 客户端]
    end

    subgraph "网络层"
        NET[TCP/IP 网络通信<br/>Socket]
    end

    subgraph "服务器端"
        SERVER[SimpleChatServer<br/>服务器主程序]
        POOL[线程池<br/>ExecutorService]
        HANDLER[客户端处理器<br/>ClientHandler]
        ROUTER[消息路由器<br/>broadcastMessage]
    end

    subgraph "数据存储层"
        MEMORY[内存存储<br/>ConcurrentHashMap]
    end

    CLI --> NET
    GUI --> NET
    TELNET --> NET

    NET --> SERVER
    SERVER --> POOL
    SERVER --> ROUTER

    POOL --> HANDLER
    HANDLER --> ROUTER
    HANDLER --> MEMORY

    ROUTER --> HANDLER
    ROUTER --> NET
    NET --> CLI
    NET --> GUI
    NET --> TELNET

    classDef serverClass fill:#e1f5fe
    classDef clientClass fill:#f3e5f5
    classDef networkClass fill:#e8f5e8

    class SERVER serverClass
    class POOL serverClass
    class HANDLER serverClass
    class ROUTER serverClass
    class MEMORY serverClass

    class CLI clientClass
    class GUI clientClass
    class TELNET clientClass

    class NET networkClass
```

---

## 🖥️ 服务器端架构

```mermaid
graph TB
    subgraph "服务器端架构"
        subgraph "主服务器"
            MAIN[ChatServer.main()]
            SS[ServerSocket<br/>端口: 8888]
        end

        subgraph "线程管理"
            TP[ExecutorService<br/>线程池]
            CT[ClientHandler<br/>客户端处理线程]
        end

        subgraph "客户端管理"
            CS[ConcurrentHashMap<br/>clients Set]
            US[用户名管理]
        end

        subgraph "消息处理"
            BM[broadcastMessage<br/>消息广播]
            UM[用户管理<br/>加入/离开]
        end

        subgraph "网络通信"
            IN[BufferedReader<br/>消息接收]
            OUT[PrintWriter<br/>消息发送]
        end
    end

    MAIN --> SS
    SS --> CT
    TP --> CT

    CT --> CS
    CT --> IN
    CT --> OUT
    CT --> US
    CT --> BM
    CT --> UM

    CS --> BM
    BM --> OUT

    classDef mainClass fill:#ffecb3
    classDef threadClass fill:#c8e6c9
    classDef dataClass fill:#bbdefb

    class MAIN mainClass
    class TP threadClass
    class CT threadClass
    class CS dataClass
    class US dataClass
    class BM dataClass
    class UM dataClass
```

---

## 💻 客户端架构

```mermaid
graph TB
    subgraph "GUI客户端架构"
        subgraph "界面层"
            FRAME[JFrame<br/>主窗口]
            PANELS[面板组件<br/>JPanel布局]
            WIDGETS[控件组件<br/>按钮、输入框]
        end

        subgraph "事件处理"
            LISTENERS[事件监听器<br/>ActionListener]
            EVENTS[用户交互事件<br/>点击、输入]
        end

        subgraph "网络层"
            SOCK[Socket<br/>网络连接]
            STREAMS[IO流<br/>输入/输出]
        end

        subgraph "线程管理"
            RTHREAD[接收线程<br/>消息接收]
            EDT[事件分发线程<br/>UI更新]
        end
    end

    EVENTS --> LISTENERS
    LISTENERS --> SOCK
    SOCK --> STREAMS

    RTHREAD --> STREAMS
    RTHREAD --> EDT
    EDT --> FRAME

    FRAME --> PANELS
    PANELS --> WIDGETS
    WIDGETS --> LISTENERS

    classDef uiClass fill:#fce4ec
    classDef eventClass fill:#f3e5f5
    classDef netClass fill:#e8f5e8
    classDef threadClass fill:#e0f2f1

    class FRAME uiClass
    class PANELS uiClass
    class WIDGETS uiClass
    class LISTENERS eventClass
    class SOCK netClass
    class STREAMS netClass
    class RTHREAD threadClass
    class EDT threadClass
```

---

## 🌐 网络通信架构

```mermaid
sequenceDiagram
    participant C as 客户端
    participant S as 服务器
    participant CH as ClientHandler
    participant P as 线程池
    participant O as 其他客户端

    Note over C,O: 连接建立阶段
    C->>S: Socket.connect(localhost:8888)
    S->>P: submit(ClientHandler任务)
    P->>CH: 启动新线程处理客户端

    Note over C,O: 用户认证阶段
    S->>C: 发送欢迎消息
    C->>S: 发送用户名
    S->>C: 广播用户加入消息

    Note over C,O: 消息通信阶段
    C->>S: 发送聊天消息
    S->>O: 广播消息给其他客户端
    O->>S: 接收消息

    Note over C,O: 连接断开阶段
    C->>S: 发送"exit"命令
    S->>C: 广播用户离开消息
    S->>S: 清理资源，移除客户端
```

---

## 📊 数据流架构

```mermaid
graph LR
    subgraph "发送数据流"
        A1[用户输入] --> A2[消息格式化]
        A2 --> A3[PrintWriter发送]
        A3 --> A4[Socket传输]
        A4 --> A5[服务器接收]
        A5 --> A6[消息广播]
        A6 --> A7[其他客户端接收]
    end

    subgraph "接收数据流"
        B1[服务器发送] --> B2[Socket传输]
        B2 --> B3[BufferedReader接收]
        B3 --> B4[消息解析]
        B4 --> B5[UI更新显示]
    end

    subgraph "管理数据流"
        C1[用户加入] --> C2[添加到clients集合]
        C2 --> C3[广播加入消息]
        C3 --> C4[更新用户状态]

        C5[用户离开] --> C6[从clients集合移除]
        C6 --> C7[广播离开消息]
        C7 --> C8[清理网络资源]
    end

    classDef sendFlow fill:#e8f5e8
    classDef recvFlow fill:#e3f2fd
    classDef manageFlow fill:#fff3e0

    class A1 sendFlow
    class A2 sendFlow
    class A3 sendFlow
    class A4 sendFlow
    class A5 sendFlow
    class A6 sendFlow
    class A7 sendFlow

    class B1 recvFlow
    class B2 recvFlow
    class B3 recvFlow
    class B4 recvFlow
    class B5 recvFlow

    class C1 manageFlow
    class C2 manageFlow
    class C3 manageFlow
    class C4 manageFlow
    class C5 manageFlow
    class C6 manageFlow
    class C7 manageFlow
    class C8 manageFlow
```

---

## 🧵 线程模型架构

```mermaid
graph TB
    subgraph "服务器线程模型"
        MT[主线程<br/>ServerSocket监听]
        TP[线程池<br/>ExecutorService]
        HT1[Handler线程1<br/>处理客户端1]
        HT2[Handler线程2<br/>处理客户端2]
        HT3[Handler线程N<br/>处理客户端N]
    end

    subgraph "客户端线程模型"
        MT_C[主线程<br/>GUI事件处理]
        RT[接收线程<br/>异步消息接收]
        EDT[事件分发线程<br/>UI更新]
    end

    MT --> TP
    TP --> HT1
    TP --> HT2
    TP --> HT3

    MT_C --> RT
    RT --> EDT
    EDT --> MT_C

    classDef mainThread fill:#ffcdd2
    classDef poolThread fill:#c8e6c9
    classDef clientThread fill:#bbdefb

    class MT mainThread
    class MT_C mainThread
    class TP poolThread
    class HT1 poolThread
    class HT2 poolThread
    class HT3 poolThread
    class RT clientThread
    class EDT clientThread
```

---

## 🔗 组件关系图

```mermaid
classDiagram
    class SimpleChatServer {
        -PORT: int
        -clients: Set~ClientHandler~
        -threadPool: ExecutorService
        +main(String[] args)
    }

    class ClientHandler {
        -socket: Socket
        -username: String
        -out: PrintWriter
        -in: BufferedReader
        +run()
        +cleanup()
        +broadcastMessage()
    }

    class SimpleChatClient {
        -SERVER_HOST: String
        -SERVER_PORT: int
        +main(String[] args)
    }

    class SimpleChatGUI {
        -chatArea: JTextArea
        -messageField: JTextField
        -connected: boolean
        +connectToServer()
        +sendMessage()
        +receiveMessages()
    }

    class ExecutorService {
        +execute(Runnable)
        +shutdown()
    }

    class ConcurrentHashMap {
        +newKeySet()
        +add(Object)
        +remove(Object)
    }

    class Socket {
        +getInputStream()
        +getOutputStream()
        +close()
    }

    SimpleChatServer "1" --> "*" ClientHandler : creates
    SimpleChatServer --> ExecutorService : manages
    SimpleChatServer --> ConcurrentHashMap : stores
    ClientHandler --> Socket : handles
    SimpleChatClient --> Socket : connects
    SimpleChatGUI --> Socket : manages

    ClientHandler --> ConcurrentHashMap : registers
    ClientHandler --> ClientHandler : broadcasts to
```

---

## 🎯 核心技术架构总结

### 1. **分层架构**
- **表示层**: GUI界面和命令行界面
- **业务逻辑层**: 消息处理、用户管理
- **网络层**: Socket通信、数据传输
- **数据层**: 内存存储、状态管理

### 2. **核心组件**
- **SimpleChatServer**: 服务器主程序，负责监听连接
- **ClientHandler**: 客户端处理器，负责单个客户端通信
- **ExecutorService**: 线程池，管理并发连接
- **ConcurrentHashMap**: 线程安全的集合，存储客户端
- **Socket**: 网络通信基础组件

### 3. **设计模式**
- **观察者模式**: 事件监听和消息通知
- **工厂模式**: 客户端处理器创建
- **策略模式**: 不同类型消息的处理策略
- **单例模式**: 资源管理（可扩展）

### 4. **关键特性**
- **多线程并发**: 支持多客户端同时连接
- **线程安全**: 使用并发集合保证数据安全
- **异步通信**: 发送和接收消息互不阻塞
- **资源管理**: 自动资源清理和异常处理
- **扩展性**: 易于添加新功能和客户端类型

这个架构设计展示了Java企业级应用开发的核心概念，是学习网络编程、多线程技术和系统设计的优秀示例。