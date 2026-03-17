package org.qazcodenarxoz.module5_2_11;

import org.springframework.boot.SpringApplication;

public class TestModule5211Application {

    public static void main(String[] args) {
        SpringApplication.from(Module5211Application::main).with(TestcontainersConfiguration.class).run(args);
    }

}
