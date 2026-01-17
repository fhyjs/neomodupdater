package org.eu.hanana.reimu.mc.updater.core.finder;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.eu.hanana.reimu.mc.updater.core.IModInfoSourceProvider;
import org.eu.hanana.reimu.mc.updater.core.ModInfo;
import org.eu.hanana.reimu.mc.updater.core.RemoteVerInfo;
import org.eu.hanana.reimu.mc.updater.core.uitl.GsonBodyHandlers;
import org.eu.hanana.reimu.mc.updater.core.uitl.HashUtil;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.HashSet;
import java.util.List;

import static org.eu.hanana.reimu.mc.updater.core.NeoChecker.newRequest;
import static org.eu.hanana.reimu.mc.updater.core.uitl.StringUtil.toStanderVersionStr;

@RequiredArgsConstructor
public class ModrinthVerFinder implements IVersionFinder{
    protected final HttpClient httpClient;
    protected final IModInfoSourceProvider provider;
    protected final String branch;
    @SneakyThrows
    @Override
    public RemoteVerInfo find(ModInfo modInfo){
        File file = new File("NOT_EXISTS_FILE_PLACEHOLDER");
        if (modInfo.file() != null) {
            file = new File(modInfo.file());
        }
        if (!file.exists()) return null;
        String sha512 = null;
        try {
            sha512 = HashUtil.sha512(file.toPath());
        } catch (Exception e) {
            return null;
        }
        var fileUrl = "https://api.modrinth.com/v2/version_file/%s?algorithm=sha512".formatted(sha512);
        HttpResponse<JsonElement> fileSend = httpClient.send(newRequest(URI.create(fileUrl)), GsonBodyHandlers.ofJson());
        if (fileSend.statusCode()!=200){
            return null;
        }
        var project_id = fileSend.body().getAsJsonObject().get("project_id").getAsString();
        var versionUrl = "https://api.modrinth.com/v2/project/%s/version?loaders=[%%22%s%%22]&game_versions=[%%22%s%%22]".formatted(project_id,getLoader(),getMcVersion());
        HttpResponse<JsonElement> verSend = httpClient.send(newRequest(URI.create(versionUrl)), GsonBodyHandlers.ofJson());
        if (verSend.statusCode()!=200){
            return null;
        }
        ComparableVersion version = null;
        var changeLog="";
        for (JsonElement jsonElement : verSend.body().getAsJsonArray()) {
            var cv = new ComparableVersion(toStanderVersionStr(jsonElement.getAsJsonObject().get("version_number").getAsString()));
            if (version==null){
                version=cv;
            }else {
                if (cv.compareTo(version)>0){
                    version=cv;
                changeLog=jsonElement.getAsJsonObject().get("changelog").getAsString();
                }
            }
        }
        if (version==null) return null;
        //if (version.compareTo(new ComparableVersion(modInfo.version()))<=0) return null;
        return new RemoteVerInfo("https://modrinth.com/project/"+project_id,changeLog,version.toString());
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
