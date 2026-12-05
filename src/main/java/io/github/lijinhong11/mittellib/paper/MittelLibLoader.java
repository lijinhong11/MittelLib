/*
 * MittelLib
 * Copyright (C) 2026 lijinhong11(mmmjjkx)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
*/
package io.github.lijinhong11.mittellib.paper;

import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.loader.PluginLoader;
import io.papermc.paper.plugin.loader.library.impl.MavenLibraryResolver;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.graph.Dependency;
import org.eclipse.aether.repository.RemoteRepository;

@SuppressWarnings("UnstableApiUsage")
public class MittelLibLoader implements PluginLoader {
    @Override
    public void classloader(PluginClasspathBuilder classpathBuilder) {
        MavenLibraryResolver mlr = new MavenLibraryResolver();
        mlr.addRepository(
                new RemoteRepository.Builder("faststats", "default", "https://repo.faststats.dev/releases").build());
        mlr.addRepository(
                new RemoteRepository.Builder("central", "default", MavenLibraryResolver.MAVEN_CENTRAL_DEFAULT_MIRROR)
                        .build());

        mlr.addDependency(new Dependency(new DefaultArtifact("org.reflections:reflections:0.10.2"), null));
        mlr.addDependency(new Dependency(new DefaultArtifact("org.bstats:bstats-bukkit:3.2.1"), null));
        mlr.addDependency(new Dependency(new DefaultArtifact("io.github.lijinhong11:MDatabase:1.2.1"), null));
        mlr.addDependency(new Dependency(new DefaultArtifact("com.ezylang:EvalEx:3.8.0"), null));
        mlr.addDependency(new Dependency(new DefaultArtifact("com.cronutils:cron-utils:9.2.1"), null));
        mlr.addDependency(new Dependency(new DefaultArtifact("dev.faststats.metrics:bukkit:0.33.0"), null));

        classpathBuilder.addLibrary(mlr);
    }
}
