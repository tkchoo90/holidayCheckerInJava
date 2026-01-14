package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class Main {

    static void main(String[] args) {

        try {
            if (args.length == 0) {
                throw new Exception("Please provide country name");
            }
            System.out.println("Country provided: " + args[0]);
            var countryToCodeMap = initialiseCountries();
            int currentYear = Year.now().getValue();
            var countryCode = countryToCodeMap.get(args[0]);
            if (Objects.isNull(countryCode)) {
                throw new Exception("Unable to locate information for country: " + args[0]);
            }
            var holidays = getHolidays(currentYear, countryCode);
            if (!holidays.isEmpty()) {
                var nextHoliday = holidays.stream().filter(hol -> LocalDate.parse(hol.getDate()).isAfter(LocalDate.now())).findFirst();
                if (nextHoliday.isPresent()) {
                    System.out.println("Next holiday: " + nextHoliday.get().getName() + " , Date: " + nextHoliday.get().getDate());
                } else {
                    System.out.println("No holiday found for " + countryCode);
                }
            } else {
                throw new Exception("Unable to locate information for country: " + args[0]);
            }
        } catch (InterruptedException e) {
            System.out.println("InterruptedException encountered, ending program: " + e);
        } catch (IOException e) {
            System.out.println("IOException encountered, ending program: " + e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

    public static Map<String, String> initialiseCountries() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://date.nager.at/api/v3/AvailableCountries"))
                .method("GET", HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        ObjectMapper mapper = new ObjectMapper();

        List<Country> countries = mapper.readValue(response.body(), new TypeReference<>() {
        });
        Map<String, String> countryToCodeMap = countries.stream().collect(Collectors.toMap(Country::getName, Country::getCountryCode, (existing, duplicate) -> existing));
        return countryToCodeMap;
    }

    public static List<Holiday> getHolidays(int year, String countryCode) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://date.nager.at/api/v3/PublicHolidays/" + year + "/" + countryCode))
                .method("GET", HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        ObjectMapper mapper = new ObjectMapper();

        List<Holiday> holidays = mapper.readValue(response.body(), new TypeReference<>() {
        });
        return holidays;
    }
}
