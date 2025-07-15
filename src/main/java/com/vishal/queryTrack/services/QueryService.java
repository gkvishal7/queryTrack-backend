package com.vishal.queryTrack.services;

import com.vishal.queryTrack.dto.GenericResponse;
import com.vishal.queryTrack.dto.QueryRequest;

public interface QueryService {
    GenericResponse<Object> getQueries();
    GenericResponse<Object> addQuery(QueryRequest request);
    GenericResponse<Object> updateQuery(QueryRequest request, Long queryId);
    GenericResponse<Object> deleteQuery(Long queryId);
}