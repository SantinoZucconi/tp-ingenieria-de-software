package ar.uba.fi.ingsoft1.todo_template.common;

import org.springframework.stereotype.Service;

import lombok.NoArgsConstructor;

@NoArgsConstructor
@Service
public class UtilService {
    public String getTokenFromAuthHeader(String header) {
        String token = header.substring(7);
        return token;
    }
}

