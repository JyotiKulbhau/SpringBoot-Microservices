\# Spring Boot Microservices Architecture



A hands-on Microservices application developed using Java 17, Spring Boot and Spring Cloud. This project demonstrates independent microservices, REST API communication, service discovery and centralized API routing.



\## 🚀 Technologies Used



\- Java 17

\- Spring Boot

\- Spring Cloud

\- Spring Cloud Netflix Eureka

\- Spring Cloud Gateway

\- Spring Data JPA

\- Hibernate

\- MySQL

\- Maven

\- REST APIs

\- Postman



\## 🏗️ Project Architecture



The application consists of five independent services:



1\. User-Service

2\. Product-Service

3\. Order-Service

4\. API-Gateway

5\. Eureka-Server



\### Architecture Diagram



```text

&#x20;                 Client / Postman

&#x20;                        |

&#x20;                        |

&#x20;                 API Gateway

&#x20;                   Port 8080

&#x20;                        |

&#x20;            -------------------------

&#x20;            |           |           |

&#x20;            v           v           v

&#x20;       User-Service Product-Service Order-Service

&#x20;         :8081         :8082          :8083

&#x20;                         |

&#x20;                   :8084 (Instance 2)

&#x20;            |           |           |

&#x20;            -------------------------

&#x20;                        |

&#x20;                        v

&#x20;                  Eureka Server

&#x20;                    Port 8761

```



\## 📁 Microservices Details



\### 1. User-Service

\- Manages user information.

\- Provides REST APIs to create and retrieve users.

\- Uses Spring Data JPA for database operations.

\- Port: 8081



\### 2. Product-Service

\- Manages product information.

\- Provides product details and availability.

\- Supports multiple service instances.

\- Ports: 8082 and 8084



\### 3. Order-Service

\- Handles order creation.

\- Validates user information through User-Service.

\- Checks product availability through Product-Service.

\- Communicates with other services using REST clients.

\- Port: 8083



\### 4. API-Gateway

\- Acts as a single entry point for client requests.

\- Routes requests to appropriate microservices.

\- Port: 8080



\### 5. Eureka-Server

\- Provides service discovery.

\- Registers and maintains service instances.

\- Allows microservices to discover one another.

\- Port: 8761



\## 🔄 Service Communication



\- Client requests enter through API Gateway.

\- API Gateway forwards requests to the appropriate service.

\- Order-Service communicates with User-Service and Product-Service.

\- Eureka Server maintains registered service instances.

\- Product-Service supports multiple running instances.



\## ▶️ How to Run the Project



Start the services in the following order:



1\. Eureka-Server

2\. User-Service

3\. Product-Service

4\. Order-Service

5\. API-Gateway



\### Eureka Dashboard



Open the following URL:



http://localhost:8761



Verify that all services are registered and showing UP status.



\### API Gateway



Base URL:



http://localhost:8080



\## 🧪 API Testing



All REST APIs can be tested using Postman.



Example endpoints (subject to configured Gateway routes):



\- User APIs: `/users/\*\*`

\- Product APIs: `/products/\*\*`

\- Order APIs: `/orders/\*\*`



\## 🎯 Learning Objectives



This project demonstrates practical implementation of:



\- Microservices Architecture

\- Service Discovery using Netflix Eureka

\- API Gateway using Spring Cloud Gateway

\- Inter-service REST communication

\- Multiple service instances

\- Spring Data JPA

\- REST API development

\- Distributed application development



\## 👨‍💻 Author



\*\*Jyoti Kulbhau\*\*



GitHub: https://github.com/JyotiKulbhau



\---



⭐ If you find this project useful, feel free to explore the repository and its source code.

