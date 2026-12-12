/*
 * Copyright 2021 Patrik Karlström.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package se.trixon.cric.core;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.File;
import java.util.ArrayList;
import java.util.TreeSet;
import java.util.UUID;
import org.apache.commons.lang3.StringUtils;
import se.trixon.almond.fx.component.editable_list.EditableListItem;

/**
 *
 * @author Patrik Karlström
 */
public class Task implements EditableListItem {

    @JsonProperty("bindServices")
    private boolean mBindServices;
    @JsonProperty("compress")
    private int mCompress = 6;
    @JsonProperty("description")
    private String mDescription;
    @JsonProperty("endian")
    private int mEndian;
    @JsonProperty("uuid")
    private String mId = UUID.randomUUID().toString();
    @JsonProperty("ignoreSigning")
    private boolean mIgnoreSigning;
    @JsonProperty("jlink")
    private File mJlink;
    @JsonProperty("last_run")
    private long mLastRun;
    @JsonProperty("launcher")
    private String mLauncher;
    @JsonProperty("modulePaths")
    private ArrayList<ModulePath> mModulePaths;
    @JsonProperty("name")
    private String mName;
    @JsonProperty("noHeaders")
    private boolean mNoHeaders;
    @JsonProperty("noManPages")
    private boolean mNoManPages;
    private transient final Options mOptions = Options.getInstance();
    @JsonProperty("output")
    private File mOutput;
    @JsonProperty("stripDebug")
    private boolean mStripDebug;
    private transient StringBuilder mValidationErrorBuilder = new StringBuilder();

    public Task() {
    }

    public ArrayList<String> getCommand() {
        var command = new ArrayList<String>();
        command.add(getJlinkString());

        if (mOptions.isJlinkDebug()) {
            command.add("-J-Djlink.debug=true");
        }

        if (mOptions.isJlinkVerbose()) {
            command.add("--verbose");
        }

        if (mBindServices) {
            command.add("--bind-services");
        }

        if (mIgnoreSigning) {
            command.add("--ignore-signing-information");
        }

        if (mNoHeaders) {
            command.add("--no-header-files");
        }

        if (mNoManPages) {
            command.add("--no-man-pages");
        }

        if (mStripDebug) {
            command.add("--strip-java-debug-attributes");
        }

        command.add("--compress");
        command.add("zip-%d".formatted(mCompress));

        if (mEndian > 0) {
            command.add("--endian");
            command.add(new String[]{"", "little", "big"}[mEndian]);
        }

        var paths = new ArrayList<String>();
        var modules = new ArrayList<String>();
        for (var modulePath : mModulePaths) {
            paths.add(modulePath.mDirectory.getPath());
            modules.addAll(modulePath.getSelectedModules());
        }

        command.add("--module-path");
        command.add(String.join(File.pathSeparator, paths));

        command.add("--add-modules");
        command.add(String.join(",", modules));

        if (StringUtils.isNotBlank(mLauncher)) {
            command.add("--launcher");
            command.add(mLauncher);
        }

        command.add("--output");
        command.add(mOutput.getPath());

        //command.add("--save-opts");
        //command.add("%s/saved-opts".formatted(mOutput.getPath()));
        return command;
    }

    public int getCompress() {
        return mCompress;
    }

    public String getCompressString() {
        return "Zip-%d".formatted(mCompress);
    }

    public String getDescription() {
        return StringUtils.defaultString(mDescription);
    }

    public int getEndian() {
        return mEndian;
    }

    public String getEndianString() {
        return new String[]{"Native", "Little", "Big"}[mEndian];
    }

    public String getId() {
        return mId;
    }

    public File getJlink() {
        return mJlink;
    }

    public String getJlinkString() {
        return getJlink().getPath();
    }

    public long getLastRun() {
        return mLastRun;
    }

    public String getLauncher() {
        return mLauncher;
    }

    public ArrayList<ModulePath> getModulePaths() {
        if (mModulePaths == null) {
            mModulePaths = new ArrayList<>();
        }

        return mModulePaths;
    }

    @Override
    public String getName() {
        return mName;
    }

    public File getOutput() {
        return mOutput;
    }

    public String getOutputAsString() {
        return mOutput == null ? "" : mOutput.getPath();
    }

    public String getValidationError() {
        return mValidationErrorBuilder.toString();
    }

    public boolean isBindServices() {
        return mBindServices;
    }

    public boolean isIgnoreSigning() {
        return mIgnoreSigning;
    }

    public boolean isNoHeaders() {
        return mNoHeaders;
    }

    public boolean isNoManPages() {
        return mNoManPages;
    }

    public boolean isStripDebug() {
        return mStripDebug;
    }

    public boolean isValid() {
        mValidationErrorBuilder = new StringBuilder();

        if (!new File(getJlinkString()).isFile()) {
            addValidationError("Invalid jlink");
        }

        if (mOutput == null || StringUtils.isBlank(mOutput.getPath())) {
            addValidationError("Invalid output directory");
        }

        for (var modulePath : mModulePaths) {
            if (!modulePath.mDirectory.isDirectory()) {
                addValidationError("Invalid module directory: " + modulePath.mDirectory.getPath());
            }
        }

        return mValidationErrorBuilder.length() == 0;
    }

    public void setBindServices(boolean bindServices) {
        mBindServices = bindServices;
    }

    public void setCompress(int compress) {
        mCompress = compress;
    }

    public void setDescription(String description) {
        mDescription = description;
    }

    public void setEndian(int endian) {
        mEndian = endian;
    }

    public void setId(String id) {
        mId = id;
    }

    public void setIgnoreSigning(boolean ignoreSigning) {
        mIgnoreSigning = ignoreSigning;
    }

    public void setJlink(File jlink) {
        mJlink = jlink;
    }

    public void setLastRun(long lastRun) {
        mLastRun = lastRun;
    }

    public void setLauncher(String launcher) {
        mLauncher = launcher;
    }

    public void setModulePaths(ArrayList<ModulePath> modulePaths) {
        mModulePaths = modulePaths;
    }

    public void setName(String name) {
        mName = name;
    }

    public void setNoHeaders(boolean noHeaders) {
        mNoHeaders = noHeaders;
    }

    public void setNoManPages(boolean noManPages) {
        mNoManPages = noManPages;
    }

    public void setOutput(File dest) {
        mOutput = dest;
    }

    public void setStripDebug(boolean stripDebug) {
        mStripDebug = stripDebug;
    }

    @Override
    public String toString() {
        return mName;
    }

    private void addValidationError(String string) {
        mValidationErrorBuilder.append(string).append("\n");
    }

    public static class ModulePath {

        @JsonProperty("directory")
        private File mDirectory;
        @JsonProperty("selectedModules")
        private TreeSet<String> mSelectedModules;

        public ModulePath() {
        }

        public File getDirectory() {
            return mDirectory;
        }

        public TreeSet<String> getSelectedModules() {
            return mSelectedModules;
        }

        public void setDirectory(File directory) {
            mDirectory = directory;
        }

        public void setSelectedModules(TreeSet<String> selectedModules) {
            mSelectedModules = selectedModules;
        }

    }
}
