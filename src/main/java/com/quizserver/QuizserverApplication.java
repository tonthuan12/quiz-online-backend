package com.quizserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@SpringBootApplication
public class QuizserverApplication {

	public static void main(String[] args) {
		SpringApplication.run(QuizserverApplication.class, args);
	}

	// ✅ Thêm cấu hình phục vụ file tĩnh trong thư mục "uploads"
	@Bean
	public WebMvcConfigurer webMvcConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addResourceHandlers(ResourceHandlerRegistry registry) {
				// Lấy đường dẫn tuyệt đối tới thư mục uploads
				Path uploadDir = Paths.get("uploads");
				String uploadPath = uploadDir.toFile().getAbsolutePath();

				// Cấu hình để truy cập qua đường dẫn http://localhost:8080/uploads/...
				registry.addResourceHandler("/uploads/**")
						.addResourceLocations("file:" + uploadPath + "/");
			}
		};
	}
}
