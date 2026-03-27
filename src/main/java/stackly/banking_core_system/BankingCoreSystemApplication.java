package stackly.banking_core_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class BankingCoreSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankingCoreSystemApplication.class, args);
	}

}
