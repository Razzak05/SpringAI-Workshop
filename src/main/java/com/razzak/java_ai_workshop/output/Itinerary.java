package com.razzak.java_ai_workshop.output;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class Itinerary {
    private List<Activity> itinerary;
}