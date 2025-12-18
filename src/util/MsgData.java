package util;

import java.io.Serializable;

import lombok.Data;
import lombok.ToString;

@ToString
@Data
public class MsgData<T> implements Serializable{
    private MsgType type;
    private T data;

    public MsgData(MsgType type, T data) {
        this.type = type;
        this.data = data;
    }
}
