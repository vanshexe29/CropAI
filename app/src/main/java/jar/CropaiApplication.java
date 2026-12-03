package jar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication
public class CropaiApplication {

	public static void main(String[] args) {
		SpringApplication.run(CropaiApplication.class, args);
	}
}