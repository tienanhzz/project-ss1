package collocation_chatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
		"cmab",
		"collocation_chatbot",
		"controller",
		"dto",
		"service",
		"repository"
})
public class CollocationChatbotApplication {

	public static void main(String[] args) {
		SpringApplication.run(CollocationChatbotApplication.class, args);
	}

}