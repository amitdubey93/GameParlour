package io.h2o.GameParlour;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;

@SpringBootApplication
public class GameParlourApplication {

	public static void main(String[] args) throws IOException {
		SpringApplication.run(GameParlourApplication.class, args);
		//excCommand();
	}

	public static void excCommand() throws IOException {
		Runtime rt = Runtime.getRuntime();
		String url = "http://localhost:8080";
		try {
			Process process = rt.exec(new String[]{"cmd.exe", "/C", "start", "chrome", url});
			if(process.isAlive()){
				System.err.println("process is running");
				System.err.println(process.info());
			}

		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		System.err.println("excCommand");
	}
}
