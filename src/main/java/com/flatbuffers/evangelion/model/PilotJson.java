package com.flatbuffers.evangelion.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PilotJson {
    private int id;
    private String name;
    private String evaUnit;
}
