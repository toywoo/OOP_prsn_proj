package ingame;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ranker implements Serializable {
    private String name;
    private int score;

    public String toString() {
        return name + " " + score;
    }
}
