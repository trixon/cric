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
package se.trixon.cric.ui;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;
import javax.swing.JFileChooser;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.controlsfx.control.ListSelectionView;
import se.trixon.almond.assets.dictionaries.Dict;
import se.trixon.almond.fx.FxHelper;
import se.trixon.almond.fx.component.FileChooserPane;
import se.trixon.almond.nbp.Almond;
import se.trixon.almond.swingfx.component.FileChooserPaneSwingFx;
import se.trixon.cric.core.Task;
import se.trixon.cric.core.Task.ModulePath;

/**
 *
 * @author Patrik Karlström
 */
public class ModulePathTab extends Tab {

    private final BorderPane mBorderPane = new BorderPane();
    private final FileChooserPaneSwingFx mFileChooserPane;
    private final ListSelectionView<String> mListSelectionView;
    private final Task mTask;

    public ModulePathTab(Task task, int tabCounter, ModulePath modulePath) {
        mTask = task;
        mFileChooserPane = new FileChooserPaneSwingFx(Dict.PATH.toString(), Dict.PATH.toString(), Almond.getFrame(), JFileChooser.DIRECTORIES_ONLY);
        mListSelectionView = new ListSelectionView<>();
        ((Label) mListSelectionView.getSourceHeader()).setText(Dict.AVAILABLE.toString());
        ((Label) mListSelectionView.getTargetHeader()).setText(Dict.SELECTED.toString());
        mBorderPane.setTop(mFileChooserPane);
        mBorderPane.setCenter(mListSelectionView);

        FxHelper.setPadding(FxHelper.getUIScaledInsets(8, 0, 0, 0), mFileChooserPane);

        setClosable(tabCounter > 0);
        setContent(mBorderPane);
        setText("module-path #" + tabCounter);

        if (modulePath != null) {
            load(modulePath);
        }

        initListeners();
    }

    ModulePath getModulePath() {
        var modulePath = new ModulePath();
        modulePath.setDirectory(mFileChooserPane.getPath());
        modulePath.setSelectedModules(new TreeSet<>(mListSelectionView.getTargetItems()));

        return modulePath;
    }

    void select(String modules) {
        for (var module : StringUtils.split(modules)) {
            if (mListSelectionView.getSourceItems().contains(module)) {
                mListSelectionView.getSourceItems().remove(module);
                mListSelectionView.getTargetItems().add(module);
            }
        }
    }

    private void initListeners() {
        mFileChooserPane.getTextField().textProperty().addListener((observable, oldValue, newValue) -> {
            var file = new File(newValue);
            if (file.isDirectory()) {
                rescanModuleDirectory(file);
            } else {
                mListSelectionView.getSourceItems().clear();
            }
        });

        mFileChooserPane.setFileChooserListener(new FileChooserPane.FileChooserListener() {
            @Override
            public void onFileChooserCancel(FileChooserPane chooserPane) {
            }

            @Override
            public void onFileChooserCheckBoxChange(FileChooserPane chooserPane, boolean selected) {
            }

            @Override
            public void onFileChooserDrop(FileChooserPane chooserPane, File file) {
                rescanModuleDirectory(file);
            }

            @Override
            public void onFileChooserDrop(FileChooserPane chooserPane, List<File> files) {
            }

            @Override
            public void onFileChooserOk(FileChooserPane chooserPane, File file) {
                rescanModuleDirectory(file);
            }

            @Override
            public void onFileChooserOk(FileChooserPane chooserPane, List<File> files) {
            }

            @Override
            public void onFileChooserPreSelect(FileChooserPane chooserPane) {
            }
        });
    }

    private void load(ModulePath modulePath) {
        mFileChooserPane.setPath(modulePath.getDirectory());

        rescanModuleDirectory(mFileChooserPane.getPath());

        mListSelectionView.getSourceItems().removeAll(modulePath.getSelectedModules());
        mListSelectionView.getTargetItems().setAll(modulePath.getSelectedModules());
    }

    private void rescanModuleDirectory(File dir) {
        mListSelectionView.getSourceItems().clear();
        var modules = new TreeSet<String>();
        try {
            var moduleFile = new File(dir, "modules");
            var jlinkFile = mTask.getJlink();
            var executableSuffix = jlinkFile.getName().toLowerCase().endsWith(".exe") ? ".exe" : "";
            var jimageFile = new File(jlinkFile.getParentFile(), "jimage" + executableSuffix);

            if (moduleFile.isFile() && jlinkFile.isFile() && jimageFile.isFile()) {
                var process = new ProcessBuilder(
                        jimageFile.getPath(), "list", moduleFile.getPath())
                        .redirectErrorStream(true)
                        .start();

                try (var lines = IOUtils.lineIterator(process.getInputStream(), StandardCharsets.UTF_8)) {
                    while (lines.hasNext()) {
                        var trimmed = lines.next().trim();
                        if (trimmed.startsWith("Module:")) {
                            var name = trimmed.substring("Module:".length()).trim();
                            if (!name.isEmpty() && !mListSelectionView.getTargetItems().contains(name)) {
                                modules.add(name);
                            }
                        }
                    }
                }
                var exitCode = process.waitFor();
                if (exitCode != 0) {
                    throw new java.io.IOException("jimage list exited with code " + exitCode);
                }
            } else {
                modules = FileUtils.listFiles(dir, new String[]{"jmod"}, false).stream()
                        .map(f -> FilenameUtils.getBaseName(f.getName()))
                        .filter(s -> !mListSelectionView.getTargetItems().contains(s))
                        .collect(Collectors.toCollection(TreeSet::new));
            }
        } catch (IOException | InterruptedException e) {

        }

        mListSelectionView.getSourceItems().setAll(modules);
    }
}
