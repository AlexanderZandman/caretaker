package eai.caretaker.environment.tasks;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.openmeteo.sdk.VariablesWithTime;
import com.openmeteo.sdk.VariablesSearch;
import com.openmeteo.sdk.WeatherApiResponse;
import com.openmeteo.sdk.Aggregation;
import com.openmeteo.sdk.Model;
import com.openmeteo.sdk.Variable;
import com.openmeteo.sdk.VariableWithValues;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ForecastTask {
    private static final Logger log = LoggerFactory.getLogger(ForecastTask.class);
    private RestClient client = RestClient.create("https://api.open-meteo.com");

    private WeatherApiResponse getWeatherResponse() {
        byte[] data = client.get().uri(uri -> uri.path("/v1/forecast")
                .queryParam("latitude", 52.859970)
                .queryParam("longitude", 6.416594)
                .queryParam("daily", "temperature_2m_max")
                .queryParam("timezone", "Europe/Amsterdam")
                .queryParam("format", "flatbuffers")
                .build())
                .retrieve()
                .body(byte[].class);
        ByteBuffer buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        buffer.position(4);
        return WeatherApiResponse.getRootAsWeatherApiResponse(buffer);
    }

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.MINUTES)
    public void reportWeatherVariable() {
        VariablesWithTime daily = getWeatherResponse().daily();
        VariableWithValues tempmax = new VariablesSearch(daily).variable(Variable.temperature)
                .aggregation(Aggregation.maximum).first();
    }
}
