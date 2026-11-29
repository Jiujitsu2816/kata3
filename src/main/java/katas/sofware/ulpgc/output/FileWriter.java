package katas.sofware.ulpgc.output;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import katas.sofware.ulpgc.model.CompletedSummary;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileWriter {

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    public void write(CompletedSummary sumary, Path destination)throws IOException {
        Path parent = destination.toAbsolutePath().getParent();
        if(parent != null){
            Files.createDirectories(parent);
        }try(Writer write = Files.newBufferedWriter(destination)){
            gson.toJson(sumary, write);
        }
    }
}
