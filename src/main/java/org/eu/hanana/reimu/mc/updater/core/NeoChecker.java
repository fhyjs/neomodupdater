package org.eu.hanana.reimu.mc.updater.core;

import lombok.Getter;
import lombok.Setter;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.eu.hanana.reimu.mc.updater.NeoModUpdater;
import org.eu.hanana.reimu.mc.updater.core.finder.IVersionFinder;
import org.eu.hanana.reimu.mc.updater.core.finder.ModrinthVerFinder;
import org.eu.hanana.reimu.mc.updater.core.finder.OfficialVerFinder;

import java.io.Closeable;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadFactory;
import java.util.function.Consumer;

/**
 * Not need to invoke NeoChecker#close()
 * This util need to be close in IModInfoSourceProvider#onCheckFinished(NeoChecker)
 */
public class NeoChecker {
    public static final String RECOMMENDED = "recommended";
    public static final String LATEST = "latest";
    // 最大同时执行的“检查任务”数量
    private static final int MAX_CONCURRENT = 4;

    private final Semaphore semaphore = new Semaphore(MAX_CONCURRENT+1);

    private final ThreadFactory threadFactory =
            Thread.ofVirtual()
                    .name("%s-thread-".formatted(NeoModUpdater.MODID), 0)
                    .factory();

    private final ExecutorService executor =
            Executors.newThreadPerTaskExecutor(threadFactory);
    private final IModInfoSourceProvider provider;
    private final String branch;
    protected HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .connectTimeout(Duration.ofSeconds(30))
            .proxy(ProxySelector.getDefault())
            .build();
    protected List<IVersionFinder> finders;
    @Setter
    protected Consumer<NeoChecker> onFinish = neoChecker -> {};
    @Getter
    private final List<ModInfo> outOfDataMods=new ArrayList<>();

    public NeoChecker(IModInfoSourceProvider provider,String branch){
        this.provider = provider;
        this.branch=branch;
        finders = new ArrayList<>(List.of(
                new ModrinthVerFinder(client, provider, branch),
                new OfficialVerFinder(client, provider, branch)
        ));
    }
    public void checkByModInfo(ModInfo modInfo){
        try {

            // ====== 你的检查逻辑 ======
            provider.onStatusChangedCallback(modInfo,EnumVersionCheckStatus.CHECKING,null);
            RemoteVerInfo result =null;
            for (IVersionFinder finder : finders) {
                result = finder.find(modInfo);
                if (result!=null) break;
            }
            if (result==null){
                NeoModUpdater.LOGGER.debug("No finder found version file for {}",modInfo.id());
                provider.onStatusChangedCallback(modInfo,EnumVersionCheckStatus.UNKNOWN,null);
                return;
            }
            ComparableVersion comparableVersion = new ComparableVersion(result.version());
            if (comparableVersion.compareTo(new ComparableVersion(modInfo.version()))<=0){
                NeoModUpdater.LOGGER.debug("No update for {}",modInfo.id());
                provider.onStatusChangedCallback(modInfo,EnumVersionCheckStatus.UP_TO_DATE,result);
                return;
            }
            NeoModUpdater.LOGGER.debug("Found update for {}",modInfo.id());
            provider.onStatusChangedCallback(modInfo,EnumVersionCheckStatus.NEED_UPDATE,result);
            outOfDataMods.add(modInfo);

        } catch (Exception e) {
            NeoModUpdater.LOGGER.error("Error chacking mod {}",modInfo.id(),e);
            provider.onStatusChangedCallback(modInfo,EnumVersionCheckStatus.ERROR,e);
        } finally {
            checkedModInfo.add(modInfo);
            if (checkedModInfo.size()==allModInfo.size()){
                provider.onCheckFinished(this);
                onFinish.accept(this);
            }
            semaphore.release();
        }
    }
    public static HttpRequest newRequest(URI uri) {
        return HttpRequest.newBuilder()
                .uri(uri)
                //.header("Accept-Encoding", "gzip")
                .build();
    }
    protected List<ModInfo> allModInfo=new ArrayList<>();
    protected List<ModInfo> checkedModInfo=new ArrayList<>();
    public void startAsyncCheck(){
        executor.submit(()->{
            provider.onStartChacking();
            allModInfo = provider.getAllModInfoGetter();
            checkedModInfo.clear();
            for (ModInfo modInfo : allModInfo) {
                try {
                    semaphore.acquire(); // ⛔ 超过最大并发就阻塞（不会占 OS 线程）
                } catch (InterruptedException ignored) {
                }
                executor.submit(()->checkByModInfo(modInfo));
            }
        });
    }
    public void close() {
        Thread.startVirtualThread(()->{
            executor.close();
            client.close();
            NeoModUpdater.LOGGER.debug("{} closed",this);
        });
    }
}
