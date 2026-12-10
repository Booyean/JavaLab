package lab;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Claims {
    private final ConcurrentHashMap<AssetId, UUID> owners = new ConcurrentHashMap<>();

    public boolean claim(AssetId asset, UUID token) {
        return owners.putIfAbsent(asset, token) == null;
    }

    public boolean release(AssetId asset, UUID token) {
        return owners.remove(asset, token);
    }
}
