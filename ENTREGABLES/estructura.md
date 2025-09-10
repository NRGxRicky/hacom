hacom-order-processor/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── hacom/
│   │   │           └── hacom_order_processor/
│   │   │               ├── config/
│   │   │               │   └── AppConfig.java
│   │   │               ├── actor/
│   │   │               │   └── OrderProcessorActor.java
│   │   │               ├── controller/
│   │   │               │   └── OrderController.java
│   │   │               ├── grpc/
│   │   │               │   └── OrderServiceGrpcImpl.java
│   │   │               ├── model/
│   │   │               │   └── Order.java
│   │   │               ├── repository/
│   │   │               │   └── OrderRepository.java
│   │   │               ├── smpp/
│   │   │               │   └── SmppClient.java
│   │   │               └── HacomOrderProcessorApplication.java
│   │   └── resources/
│   │       ├── proto/
│   │       │   └── order_service.proto
│   │       ├── application.yml
│   │       └── log4j2.yml
│   └── test/
│       └── java/
│           └── com/
│               └── hacom/
│                   └── hacom_order_processor/
│                       └── HacomOrderProcessorApplicationTests.java
├── build.gradle
├── gradlew
├── gradlew.bat
├── settings.gradle
└── README.md