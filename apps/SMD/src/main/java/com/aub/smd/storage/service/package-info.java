/**
 * Public part of module <b>storage</b>: check and save images ({@code ImageValidator}, {@code ImageStorage}).
 * {@code FileSystemImageStorage} is public only so storage/config can build it: other modules use {@code ImageStorage}.
 * <p>
 * Other modules may import this package only if they list "storage :: service" in their allowedDependencies.
 */
@NamedInterface("service")
package com.aub.smd.storage.service;

import org.springframework.modulith.NamedInterface;
