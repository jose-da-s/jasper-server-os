/*
 * Copyright (C) 2025-2026 the Jasper Server OS Authors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 * Copyright (C) 2005-2023. Cloud Software Group, Inc. All Rights Reserved.
 * http://www.jaspersoft.com.
 *
 * Unless you have purchased a commercial license agreement from Jaspersoft,
 * the following license terms apply:
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */

package com.jaspersoft.jasperserver.api.metadata.common.domain.util;

import com.google.common.base.*;
import com.google.common.collect.FluentIterable;
import com.jaspersoft.jasperserver.api.metadata.common.domain.ReferenceDescriptor;
import com.jaspersoft.jasperserver.api.metadata.common.domain.ResourceReference;
import com.jaspersoft.jasperserver.api.metadata.common.domain.SourceDescriptor;

import java.util.List;
import java.util.Set;

import static com.google.common.collect.Sets.filter;
import static com.google.common.collect.Sets.newHashSet;

/**
 *
 * @author schubar
 *
 */
public class RefSets {

    public static final Predicate<ReferenceDescriptor> UNRESOLVED_PREDICATE = new Predicate<ReferenceDescriptor>() {
        @Override
        public boolean apply(ReferenceDescriptor input) {
            return SrcSets
                .hasUnresolved(input.getSources());
        }
    };

    public static final Predicate<ReferenceDescriptor> RESOLVED_PREDICATE = Predicates.not(UNRESOLVED_PREDICATE);

    public static <T extends ReferenceDescriptor> boolean hasUnresolved(Set<T> references) {
        return !filterUnresolved(references).isEmpty();
    }

    public static <T extends ReferenceDescriptor> Set<T> filterUnresolved(Set<T> references) {
        Preconditions.checkNotNull(references);

        return filter(references, UNRESOLVED_PREDICATE);
    }

    public static  Set<ReferenceDescriptor> filterResolved(Set<ReferenceDescriptor> references) {
        Preconditions.checkNotNull(references);

        return filter(references, RESOLVED_PREDICATE);
    }

    public static  <T extends ReferenceDescriptor> Set<SourceDescriptor> collectSources(Set<T> references) {
        Preconditions.checkNotNull(references);

        return FluentIterable.from(references).transformAndConcat(new Function<T, Set<SourceDescriptor>>() {
			@Override
            public Set<SourceDescriptor> apply(T input) {
                return (Set<SourceDescriptor>) input.getSources();
            }
        }).toSet();
    }

    public static  <T extends ReferenceDescriptor> Set<SourceDescriptor> collectUnresolvedSources(Set<T> references) {
        Preconditions.checkNotNull(references);

        return FluentIterable.from(references).filter(UNRESOLVED_PREDICATE).transformAndConcat(new Function<T, Set<SourceDescriptor>>() {
            @Override
            public Set<SourceDescriptor> apply(T input) {
                return (Set<SourceDescriptor>) input.getSources();
            }
        }).toSet();
    }

    public static  <T extends ReferenceDescriptor> Set<T> resolveAll(Set<T> references) {
        Preconditions.checkNotNull(references);

        for (T src : references) {
            SrcSets.resolveAll(src.getSources());
        }

        return references;
    }

    public static  <T extends ReferenceDescriptor> Set<T> checkAllSources(Set<T> references) {
        Preconditions.checkNotNull(references);

        for (T ref : references) {
            ref.checkSources();
        }

        return references;
    }

    public static Set<ReferenceDescriptor> newSet(List<ResourceReference> inputControls) {
        Preconditions.checkNotNull(inputControls);

        return newHashSet(FluentIterable.from(inputControls).transform(new Function<ResourceReference, ReferenceDescriptor>() {
            @Override
            public ReferenceDescriptor apply(ResourceReference input) {
                if (input.isLocal() && input.getLocalResource() instanceof ReferenceDescriptor) {

                    return (ReferenceDescriptor) input.getLocalResource();
                } else {
                    return null;
                }
            }
        }).filter(Predicates.notNull()));
    }
//
//    public static Collection<String> toStrings(Set<SourceDescriptor> sourceDescriptors) {
//        return Collections2.transform(sourceDescriptors, new Function<SourceDescriptor, String>() {
//            @Override
//            public String apply(SourceDescriptor input) {
//                return input.getId();
//            }
//        });
//    }
//
//
    public static final ToName TO_NAME = new ToName();

    public static class ToName implements Function<ReferenceDescriptor, String> {
        @Override
        public String apply(ReferenceDescriptor input) {
            return input.getName();
        }
    }

}
