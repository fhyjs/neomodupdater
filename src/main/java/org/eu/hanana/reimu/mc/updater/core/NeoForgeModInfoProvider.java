package org.eu.hanana.reimu.mc.updater.core;

import io.github.tigercrl.nonupdatereloaded.NonUpdateReloaded;
import lombok.SneakyThrows;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.VersionChecker;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.maven.artifact.versioning.ComparableVersion;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static org.eu.hanana.reimu.mc.updater.core.uitl.StringUtil.toStanderVersionStr;

public class NeoForgeModInfoProvider implements IModInfoSourceProvider{
    public static final Map<ModInfo, Tuple<EnumVersionCheckStatus,Object>> updateStatusMap = new HashMap<>();
    public static Map<ModInfo, Tuple<EnumVersionCheckStatus,Object>> getModOutOfDate(){
        var rm = new HashMap<ModInfo, Tuple<EnumVersionCheckStatus,Object>>();
        updateStatusMap.forEach((modInfo, enumVersionCheckStatusObjectTuple) -> {
            if (enumVersionCheckStatusObjectTuple.getA()==EnumVersionCheckStatus.NEED_UPDATE){
                rm.put(modInfo,enumVersionCheckStatusObjectTuple);
            }
        });
        return rm;
    }
    @Override
    public List<ModInfo> getAllModInfoGetter() {
        return ModList.get().getMods().stream().map(iModInfo -> new ModInfo(iModInfo.getModId(),toStanderVersionStr(iModInfo.getVersion().toString()),iModInfo.getUpdateURL().isPresent()?iModInfo.getUpdateURL().get().toString():null,iModInfo.getOwningFile().getFile().getFilePath().toFile().toString(),null)).toList();
    }

    @Override
    public String getMcVersion() {
        return ModList.get().getModFileById(ResourceLocation.DEFAULT_NAMESPACE).versionString();
    }

    @Override
    public void onStartChacking() {
        updateStatusMap.clear();
        for (IModInfo mod : ModList.get().getMods()) {
            putStatusToVerChecker(mod, new VersionChecker.CheckResult(VersionChecker.Status.PENDING,null,null,null));
        }
    }

    @Override
    public void onCheckFinished(NeoChecker neoChecker) {
        IModInfoSourceProvider.super.onCheckFinished(neoChecker);
    }

    @Override
    public String getLoader() {
        return "neoforge";
    }

    @Override
    public void onStatusChangedCallback(ModInfo modInfo, EnumVersionCheckStatus status,@Nullable Object extra) {
        updateStatusMap.put(modInfo,new Tuple<>(status,extra));
        var internalVersionCheckerStatus = switch (status){
            case CHECKING -> VersionChecker.Status.PENDING;
            case ERROR -> VersionChecker.Status.FAILED;
            case UP_TO_DATE, UNKNOWN -> VersionChecker.Status.UP_TO_DATE;
            case NEED_UPDATE -> VersionChecker.Status.OUTDATED;
        };
        for (IModInfo mod : ModList.get().getModFileById(modInfo.id()).getMods()) {
            if (extra!=null) {
                if (extra instanceof Exception){
                    putStatusToVerChecker(mod, new VersionChecker.CheckResult(internalVersionCheckerStatus,null,null,null));
                }else {
                    RemoteVerInfo extra1 = (RemoteVerInfo) extra;
                    putStatusToVerChecker(mod, new VersionChecker.CheckResult(internalVersionCheckerStatus, new ComparableVersion(extra1.version()), Map.of(new ComparableVersion(extra1.version()), extra1.changeLog() == null ? "" : extra1.changeLog()), extra1.homepage() == null ? "" : extra1.homepage()));
                }
            }else {
                putStatusToVerChecker(mod, new VersionChecker.CheckResult(internalVersionCheckerStatus,null,null,null));
            }
        }
        if (status==EnumVersionCheckStatus.NEED_UPDATE){
            if (FMLEnvironment.dist.isClient()){
                clientOnNeedUpadte();
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void clientOnNeedUpadte() {

        if (Minecraft.getInstance().screen instanceof TitleScreen titleScreen){
            Minecraft.getInstance().submitAsync(()->Minecraft.getInstance().setScreen(titleScreen));
        }
    }

    @SneakyThrows
    protected static void putStatusToVerChecker(IModInfo modInfo, VersionChecker.CheckResult result){
        Field results = VersionChecker.class.getDeclaredField("results");
        results.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<IModInfo, VersionChecker.CheckResult> resultMap = (Map<IModInfo, VersionChecker.CheckResult>) results.get(null);
        resultMap.put(modInfo, result);
    }
}
