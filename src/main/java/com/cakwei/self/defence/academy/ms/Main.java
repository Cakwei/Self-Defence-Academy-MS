package com.cakwei.self.defence.academy.ms;
import com.google.gson.Gson;

public class Main {
     void main(String[] args) {
        System.out.println("Starting Application");
        System.out.println(USER.ADMINISTRATOR);
         Gson gson = new Gson();



         Account a = new Account("Charlee", "123");
         System.out.println(gson.toJson(a));
     }
}
