package com.vishal.queryTrack.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vishal.queryTrack.models.Query;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/")
public class QueryController {
    
    @GetMapping("/queries")
    public String getQueries(){
        return "List of queries";
    }

    @GetMapping("/query/{Id}")
    public String getQueryDescription(@PathVariable int Id){
        return "Description of query Id";
    }

    @PostMapping("/query")
    public String addQuery(@RequestBody Query query) {
        return "Adding new Query";
    }
    
}
