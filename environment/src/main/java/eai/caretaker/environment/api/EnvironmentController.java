package eai.caretaker.environment.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import eai.caretaker.environment.tasks.ForecastTask;

@RestController
public class EnvironmentController {
    @Autowired
    ForecastTask forecastTask;

    @PostMapping("/report_variables")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ReportWeatherVariables() {
        forecastTask.reportWeatherVariable();
    }
}
