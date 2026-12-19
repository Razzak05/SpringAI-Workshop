package com.razzak.java_ai_workshop.output;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Activity {

    private String activity;
    private String location;
    private String day;
    private String time;

}