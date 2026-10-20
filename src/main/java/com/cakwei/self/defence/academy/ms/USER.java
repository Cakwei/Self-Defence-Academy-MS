package com.cakwei.self.defence.academy.ms;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class User {
    String userId, username, password, role;
    void logIn() {
        Path path = Path.of("Users.txt");
        String content = "Hello World!\n";

        try {
            // OPTION A: Overwrite content (or create the file if it doesn't exist)
            Files.writeString(path, content); 

            // OPTION B: Append content & create the file if missing
            Files.writeString(path, content, 
                StandardOpenOption.CREATE, 
                StandardOpenOption.APPEND
            );

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    void logOut() {};
}
