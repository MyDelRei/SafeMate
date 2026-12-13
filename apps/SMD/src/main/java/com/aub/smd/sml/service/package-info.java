/**
 * Public part of module <b>sml</b>: {@code SmlClient}, the only way to call SML.
 * {@code SmlTokenAuth} and {@code SmlResponseMapper} are public only so sml/config can build them:
 * other modules use {@code SmlClient}.
 * <p>
 * Other modules may import this package only if they list "sml :: service" in their allowedDependencies.
 */
@NamedInterface("service")
package com.aub.smd.sml.service;

import org.springframework.modulith.NamedInterface;
