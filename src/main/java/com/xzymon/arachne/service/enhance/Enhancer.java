package com.xzymon.arachne.service.enhance;

import com.xzymon.arachne.model.ListEntry;

public interface Enhancer {

    String getName();

    void enhance(ListEntry entry);
}
