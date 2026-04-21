package com.flight.flight_time_tracker;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

public class FlightTimeTrackerApplication {

	public static void main(String[] args) throws FileNotFoundException {
		try(FileInputStream fil = new FileInputStream("input-data.json")) {
            int i;
            while((i=fil.read())!=-1){

                System.out.print((char)i);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
