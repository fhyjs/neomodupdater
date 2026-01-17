package org.eu.hanana.reimu.mc.updater.core.finder;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.eu.hanana.reimu.mc.updater.core.IModInfoSourceProvider;
import org.eu.hanana.reimu.mc.updater.core.ModInfo;
import org.eu.hanana.reimu.mc.updater.core.RemoteVerInfo;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.eu.hanana.reimu.mc.updater.core.NeoChecker.newRequest;

@RequiredArgsConstructor
public class OfficialVerFinder implements IVersionFinder{
    protected final HttpClient httpClient;
    protected final IModInfoSourceProvider provider;
    protected final String branch;
    @SneakyThrows
    @Override
    public RemoteVerInfo find(ModInfo modInfo){
        if (modInfo.updateUrl()!=null) {
            HttpResponse<String> send = httpClient.send(newRequest(URI.create(modInfo.updateUrl())), HttpResponse.BodyHandlers.ofString());
            if (send.statusCode()!=200){
                return null;
            }
            String body = send.body();
            var json = JsonParser.parseString(body).getAsJsonObject();
            String homepage = null;
            if (json.has("homepage"))
                homepage=json.get("homepage").getAsString();
            JsonObject promos = json.get("promos").getAsJsonObject();
            var branches = new HashSet<>(List.of(getMcVersion() + "-" + getBranch(), getMcVersion() + "-latest", getMcVersion() + "-recommended"));
            String  selVer = null;
            for (String s : branches) {
                if (promos.has(s)){
                    selVer=promos.get(s).getAsString();
                    break;
                }
            }
            if (selVer==null) return null;
            String changeLog = null;
            if (json.has(getMcVersion())&&json.get(getMcVersion()).getAsJsonObject().has(selVer))
                changeLog=json.get(getMcVersion()).getAsJsonObject().get(selVer).getAsString();
            return new RemoteVerInfo(homepage,changeLog,selVer);
        }
        return null;
    }

    @Override
    public String getMcVersion() {
        return provider.getMcVersion();
    }

    @Override
    public String getLoader() {
        return provider.getLoader();
    }

    @Override
    public String getBranch() {
        return branch;
    }
}
