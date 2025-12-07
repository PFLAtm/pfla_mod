package com.pfla.pfla_mod;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

public class GsonTest {
	public static void test() {
		String json = "{\"message\": \"Hello, Minecraft!\", \"number\": 123}";

		Gson gson = new Gson();

		JsonObject obj = gson.fromJson(json, JsonObject.class);

		String message = obj.get("message").getAsString();

		int number = obj.get("number").getAsInt();

		System.out.println("message:" + message + " number: " + number);
	}
}
