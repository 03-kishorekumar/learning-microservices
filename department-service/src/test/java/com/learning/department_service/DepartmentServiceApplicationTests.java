package com.learning.department_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DepartmentServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}


//							mvn test
//                            │
//							  ▼
//					┌───────────────────────┐
//					│   Maven Surefire      │
//					└───────────┬───────────┘
//								│
//			┌───────────────────┼────────────────────┐
//			│                   │                    │
//			▼                   ▼                    ▼
//		Repository           Service              Controller
//		Test                Unit Test               Test
//        	│                   │                    │
//			▼                   ▼                    ▼
//		H2 DB              Mockito               MockMvc
//        │                   │                    │
//		  ▼                   ▼                    ▼
//		Repository          Real Service          Controller
//        │                   │                    │
//		  ▼                   ▼                 Mock Service
//		PASS                 PASS                  PASS
//        │
//		  └───────────────────┐
//							  ▼
//					Integration Test
//                            │
//							  ▼
//       					MockMvc
//                            │
//							  ▼
//							Controller
//                            │
//							  ▼
//		    				Service
//                            │
//							  ▼
//							Repository
//                            │
//							  ▼
//							  H2
//                            │
//							  ▼
//							 PASS
