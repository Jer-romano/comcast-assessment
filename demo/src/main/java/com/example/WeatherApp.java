package com.example;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Scanner;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Simple commandline application that uses the OpenWeather API to provide current weather information for cities.
 *  When starting the app, user should be greeted with a menu.
 * 1) Search for a city , 2) add city to favorites, 3) Look at favorites , 4) Update favorites, 5) Quit
 * OPTIONS
 * 1) Search for city   
 *    a) you input the city name and state. the api finds the lat and long, then finds the weather details
 *       and displays them
 * 2) Add city to favorites - prompts user to enter in a city, provided they don't already have 3 favorites. 
 * 3) Look at favorites
 *    a) Choosing this option displays up to 3 favorites and their weather details
 * 4) Update favorites
 *   a) Display user's favorites, and ask which one they would like to update. Then prompt user for the new city 
 *   b) if no favorites, say there are no favorites.
 * 5) Quit - ends the loop 
 * @author jeremyromano
 */

public class WeatherApp {
    public static void main(String[] args) throws IOException {

        Scanner scanner = new Scanner(System.in);
        WeatherService service = new WeatherService();
        Favorites userFaves = new Favorites();
        String welcomeMessage = "Welcome to OpenWeather! Please choose from the following options:\n" +
                                "1) Search for a city \n" + //
                                "2) Add a city to favorites \n" +
                                "3) List favorite cities \n" + //
                                "4) Update favorite cities\n" + //
                                "5) Quit";
           
        int choice = 0;
        //while loop continuously prompts user
        while(choice != 5) {
            System.out.println(welcomeMessage);
            System.out.print("Enter number for your choice: ");
            choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    {
                        System.out.println("\n1) City Search");
                        System.out.print("Enter City Name: ");
                        String city = scanner.nextLine();
                        WeatherData data = service.getWeatherForCity(city);
                        System.out.println(data.toString());
                        break;
                    }
                case 2:
                    {
                        System.out.println("\n2) Add a city to favorites");
                        System.out.print("Enter City Name: ");
                        String city = scanner.nextLine();
                        userFaves.addToFavorites(city);
                        break;
                    }
                case 3:
                        System.out.println("\n3) List favorite cities");
                        userFaves.listFavoritesWithInfo();
                        break;
                case 4:
                        System.out.println("\n4) Update favorite cities");
                        userFaves.listFavorites();
                        System.out.print("\nEnter the number of the city you'd like to replace: ");
                        int cityNumber = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter the name of the city you'd like to add: ");
                        String newCity = scanner.nextLine();
                        userFaves.updateFavorites(newCity, cityNumber-1);
                        System.out.println("Favorites updated");
                        break;
                case 5:
                        System.out.println("Exiting...");
                        break;
                default:
                    break;
            }
            

        }

    }
    
}

// class Coordinates {
//     double latitude;
//     double longitude; 

//     public Coordinates(double latitude, double longitude) {
//         this.latitude = latitude;
//         this.longitude = longitude;
//     }
// }

/**
 * Class for storing arraylist of favorite cities. Also contains methods for adding, updating, and listing favorites,
 * along with their weather info. 
 * @author jeremyromano
 */
class Favorites {
    ArrayList<String> faves;

    public Favorites() {
        this.faves = new ArrayList<>();
    }

    public void addToFavorites(String city) {
        if(this.faves.size() < 3) {
            this.faves.add(city);
            System.out.println(city + " added to list of favorites");
        }
        else {
            System.out.println("Maximum number of favorites (3) already added.");
        }
    }

    public void updateFavorites(String city, int position) {
        this.faves.remove(position);
        this.faves.add(position, city);
    }

    public void listFavorites() {
        for(int i = 0; i < this.faves.size(); i++) {
            System.out.println((i+1) + ") " + this.faves.get(i));
        }
    }

    public void listFavoritesWithInfo() {
        if(this.faves.isEmpty()) {
            System.out.println("Favorites list is empty.");
        }
        else {
            WeatherService service = new WeatherService();
            for (String fave : this.faves) {
                WeatherData data = service.getWeatherForCity(fave);
                System.out.println(data.toString());
            }
        }
    }

}
/*
 * Class that contains weather data for a city. Has a toString method for outputting to the commandline. 
 */
class WeatherData {
    String city; 
    String country;
    double temperature;
    String condition;
    int humidity;

    public WeatherData(String city, String country, double temperature, String condition, int humidity) {
        this.city = city;
        this.country = country;
        this.temperature = temperature;
        this.condition = condition;
        this.humidity = humidity;
    }

    @Override
    public String toString() {
        return String.format("Current weather in %s, %s : %n - Temperature: %.1f ° %n - Condition: %s %n - Humidity: %d%% %n",
         this.city, this.country, this.temperature, this.condition, this.humidity); 
    }


}

/**
 * Class that sends requests to the OpenWeather API. Uses the Java built-in HTTPClient as well as Gson (for JSON parsing)
 */
class WeatherService {
    private static final String API_KEY = "exampleAPIKey";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";

    private HttpClient client;
    private Gson gson;

    public WeatherService() {
        client = HttpClient.newHttpClient();
        gson = new Gson();
    }

    //method encodes the city name, then sends request. If response is OK, then the JSON is parsed into a 
    //WeatherData object. 
    public WeatherData getWeatherForCity(String cityName) {
        try {
            // Encode city name (handles spaces like "New York")
            String encodedCity = URLEncoder.encode(cityName, StandardCharsets.UTF_8);

            String url = String.format("%s?q=%s&units=metric", BASE_URL, encodedCity, API_KEY);

            HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .header("Accept", "application/json")
                        .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) { //OK

                JsonObject json = gson.fromJson(response.body(), JsonObject.class);

                String name = json.get("name").getAsString();
                JsonObject main = json.getAsJsonObject("main");
                JsonObject sys = json.getAsJsonObject("sys");

                double temp = main.get("temp").getAsDouble();
                int humidity = main.get("humidity").getAsInt();
                String country = sys.get("country").getAsString();

                JsonArray weatherArray = json.getAsJsonArray("weather");
                String description = weatherArray.get(0).getAsJsonObject().get("description").getAsString();
                return new WeatherData(name, country, temp, description, humidity);
            } else { //error
                System.out.println("Error: Received status code " + response.statusCode());
                System.out.println("Message: " + response.body());
                return null;
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Error occurred while fetching weather data: " + e.getMessage());
            return null;
        }
    }


}

