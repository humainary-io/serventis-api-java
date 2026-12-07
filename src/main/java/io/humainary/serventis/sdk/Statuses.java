// Copyright (c) 2025 William David Louth

package io.humainary.serventis.sdk;

import io.humainary.serventis.api.Serventis;
import io.humainary.specs.api.Specs.SpecDoc;
import io.humainary.specs.api.Specs.SpecRef;
import io.humainary.substrates.api.Substrates.Utility;

import static io.humainary.serventis.sdk.Statuses.Sign.*;
import static java.util.Objects.requireNonNull;


/// # Statuses API
///
/// The `Statuses` API provides the **universal status language** for reporting operational
/// conditions based on signal pattern analysis. It enables systems to emit structured status reports
/// that classify a subject's operational state and the statistical confidence of that classification.
///
/// ## Purpose
///
/// This API provides the **universal status vocabulary** in the semiotic ascent architecture.
/// Domain-specific signs (Resources, Tasks, Services, etc.) translate upward into status signs,
/// enabling cross-domain reasoning about operational conditions. Status reports **what is happening**,
/// not how seriously it should be treated (see [Situations] for that).
///
/// ## Important: Universal Status Layer
///
/// This API provides the **universal status layer** in the semiotic hierarchy, not monitoring implementation.
/// Domain-specific APIs (Resources, Tasks, Services) and monitoring agents translate their observations
/// into status signs. Observer agents can then reason about system health trends, stability patterns,
/// and operational trajectories using this common vocabulary without coupling to domain specifics.
///
/// **Example**: Your monitoring agent analyzes error rates and latency metrics. When it determines
/// the system is DEGRADED with MEASURED confidence, call `status.degraded(MEASURED)`.
/// Domain APIs can also emit status directly: a resource pool emits DEGRADED when utilization exceeds
/// thresholds, a task queue that is processing no work emits DEFUNCT.
///
/// ## Key Concepts
///
/// - **Status**: An instrument that emits status signal assessments for a named subject
/// - **Signal**: A pairing of status sign with statistical confidence
/// - **Sign**: The operational state classification (7 distinct states)
/// - **Dimension**: The statistical confidence of the sign assessment (TENTATIVE, MEASURED, CONFIRMED)
///
/// ## Operational Signs
///
/// The API defines 7 signs, each read against the subject's expected condition:
///
/// | Sign         | Stability | Meaning                                           |
/// |--------------|-----------|---------------------------------------------------|
/// | CONVERGING   | Improving | Moving toward its expected condition              |
/// | STABLE       | Nominal   | Holding within its expected bounds                |
/// | DIVERGING    | Degrading | Trending away from its expected condition         |
/// | ERRATIC      | Chaotic   | High in variance and unpredictable                |
/// | DEGRADED     | Impaired  | Functioning with reduced fidelity or capacity     |
/// | DEFECTIVE    | Failing   | Failing to meet its critical invariants           |
/// | DEFUNCT      | Failed    | Doing no work; ceased to function in its role     |
///
/// Each sign is read against the subject's expected condition, in the terms of the subject's own
/// kind. Not every sign applies to every kind of subject: a pattern match, for example, holds, nears
/// or falls away from holding, and is never degraded. Each kind takes the subset that applies to it.
///
/// ## Relationship to Other APIs
///
/// `Statuses` provides the universal status layer in the semiotic hierarchy:
///
/// ```
/// Domain signs → STATUS (universal) → SITUATION (actionable) → Actions
/// ```
///
/// - **Domain APIs** (Resources, Tasks, Services, etc.): Publish a `STATUS` map an application may
///   read to translate their signs upward
/// - **Probes API**: Provides raw observation data that feeds into status assessment
/// - **Situations API**: Reports situational assessments supplied by an application assessor
/// - **Sensors API**: Positional measurements an application may translate into status conditions
///
/// These are assessment stages an application may compose, not built-in translation. A Status
/// instrument emits the reading its caller supplies; it does not calculate one. [Scorecards]
/// is the supplied operator for folding domain signs into statuses; there is no built-in
/// status-to-situation operator.
///
/// ## Confidence Progression
///
/// Confidence typically progresses over time as evidence accumulates:
///
/// ```
/// TENTATIVE (initial observations) → MEASURED (strong evidence) → CONFIRMED (definitive)
/// ```
///
/// This progression allows systems to react differently based on certainty—delaying
/// action for tentative assessments while responding immediately to confirmed conditions.
///
/// ## Performance Considerations
///
/// See [io.humainary.serventis.api.Serventis.Signaler] for observation reuse and the
/// limits of performance guarantees. Measure the provider and pipeline for the intended workload.
///
/// @author William David Louth
/// @since 1.0

@Utility
@SpecDoc ( "https://github.com/humainary-io/serventis-api-spec/blob/3.17.0/SPEC.md" )
@SpecRef ( "7.1" )
public final class Statuses
  implements Serventis {

  /// The sign set of this API — the captured [Sign] constants from which caller-derived sign maps
  /// are mapped.

  @SpecRef ( "4.5" )
  public static final SignSet < Sign > SIGNS =
    SignSet.of (
      Sign.class
    );

  /// The dimension set of this API — the captured [Dimension] constants used to build
  /// status signal instances and caller-derived signal maps.

  @SpecRef ( "4.5" )
  public static final SymbolSet < Dimension > DIMENSIONS =
    SymbolSet.of (
      Dimension.class
    );

  /// Every `Sign × Dimension` status signal, built once. Package-private so that [Scorecards],
  /// which emits status signals of its own, hands out the same instances a [Status] does.

  static final SignalSet < Sign, Dimension, Signal > SIGNALS =
    SIGNS.signals (
      DIMENSIONS,
      Signal::new
    );

  private Statuses () { }

  /// Creates a Status instrument wrapping the specified pipe.
  ///
  /// @param pipe the pipe from which to create the status
  /// @return a new Status instrument for the specified pipe
  /// @throws NullPointerException if the pipe parameter is `null`

  @SpecRef ( "6.4" )
  @New
  @NotNull
  public static Status of (
    @NotNull final Pipe < ? super Signal > pipe
  ) {

    return
      new Status (
        requireNonNull ( pipe )
      );

  }

  /// Returns a pool that creates cached Status instruments from a conduit.
  ///
  /// Within the returned pool, repeated lookup of the same name returns the same instrument,
  /// created on first lookup. Separate pools have separate identity guarantees.
  ///
  /// @param conduit the conduit providing signal pipes
  /// @return a pool that creates Status instruments
  /// @throws NullPointerException if the conduit parameter is `null`

  @SpecRef ( {"6.4", "substrates:10.1"} )
  @New
  @NotNull
  public static Pool < Status > pool (
    @NotNull final Conduit < ? super Signal > conduit
  ) {

    return
      conduit.pool (
        Statuses::of
      );

  }


  /// The [Sign] enum represents the condition of a subject, read against its expected condition.

  @SpecRef ( {"4.2", "7.1"} )
  public enum Sign
    implements Serventis.Sign {

    /// Indicates the subject of observation is moving toward its expected condition, as when recovering toward target behavior

    CONVERGING,

    /// Indicates the subject of observation is holding within its expected bounds

    STABLE,

    /// Indicates the subject of observation is trending away from its expected condition

    DIVERGING,

    /// Indicates the subject of observation is high in variance and unpredictable, with no consistent direction

    ERRATIC,

    /// Indicates the subject of observation is functioning with reduced fidelity or capacity

    DEGRADED,

    /// Indicates the subject of observation is failing to meet its critical invariants

    DEFECTIVE,

    /// Indicates the subject of observation is doing no work, having ceased to function in its role

    DEFUNCT

  }


  /// The [Dimension] enum represents the statistical certainty of an operational condition classification.
  ///
  /// Dimension levels (confidence) enable graduated responses to condition changes. Systems can choose to:
  /// - **Observe** tentative conditions (log, collect more data)
  /// - **Alert** on measured conditions (notify operators, prepare responses)
  /// - **Act** on confirmed conditions (trigger automated remediation)
  ///
  /// This progression reduces false positives while maintaining responsiveness to genuine issues.

  @SpecRef ( {"4.3", "7.1"} )
  public enum Dimension
    implements Spectrum {

    /// Indicates a preliminary assessment based on initial behavioral patterns.
    ///
    /// Tentative confidence suggests the condition assessment is based on limited observations
    /// or recent changes. The system has detected a pattern but lacks sufficient evidence for
    /// stronger certainty. Typical sources: first few samples after condition change, sparse
    /// data, or high variance in observations.
    ///
    /// **Recommended response**: Observe, increase sampling, defer action.

    TENTATIVE,

    /// Indicates an established assessment with strong evidence for the condition classification.
    ///
    /// Measured confidence suggests the condition assessment is well-supported by consistent
    /// observations over time or volume. The system has collected sufficient evidence to be
    /// reasonably certain of the classification. Typical sources: sustained patterns over
    /// multiple time windows, statistically significant sample sizes, low variance.
    ///
    /// **Recommended response**: Alert operators, prepare response plans, continue monitoring.

    MEASURED,

    /// Indicates a definitive assessment with unambiguous evidence for the condition classification.
    ///
    /// Confirmed confidence indicates the condition assessment is beyond reasonable doubt,
    /// backed by overwhelming evidence or direct observation of definitive indicators.
    /// Typical sources: hard failures (service down), threshold breaches with large margins,
    /// sustained critical conditions across all metrics.
    ///
    /// **Recommended response**: Execute automated remediation, escalate immediately, take action.

    CONFIRMED

  }

  /// The [Signal] record represents the assessed operational condition of a subject within some context.
  /// It includes the sign classification as well as the statistical certainty of that classification.
  ///
  /// @param sign      the operational sign classification
  /// @param dimension the statistical certainty of the sign assessment

  @Provided
  @Immutable
  @SpecRef ( "4.4" )
  public record Signal(
    @NotNull Sign sign,
    @NotNull Dimension dimension
  ) implements Serventis.Signal < Sign, Dimension > {

    /// @throws NullPointerException if `sign` or `dimension` is `null`

    public Signal {

      requireNonNull ( sign );
      requireNonNull ( dimension );

    }

  }

  /// The [Status] class is used to emit status assessments of a subject's
  /// operational condition as well as the statistical certainty of that assessment.
  ///
  /// ## Usage
  ///
  /// Use domain-specific methods: `status.stable(Dimension.CONFIRMED)`, `status.degraded(Dimension.TENTATIVE)`
  ///
  /// Or use the generic method: `status.signal(Sign.STABLE, Dimension.CONFIRMED)`
  ///
  /// Status instruments provide semantic methods for reporting operational conditions as [Signal] emissions.

  @SpecRef ( {"6.2", "6.3", "6.5", "substrates:6.1"} )
  @Queued
  @Provided
  public static final class Status
    implements Signaler < Sign, Dimension > {

    private final Pipe < ? super Signal > pipe;

    private Status (
      final Pipe < ? super Signal > pipe
    ) {

      this.pipe =
        pipe;

    }

    /// Emits a `CONVERGING` sign with the specified dimension.
    ///
    /// Convenience method for reporting that the subject is moving toward its expected condition.
    /// Equivalent to calling `signal(Sign.CONVERGING, dimension)`.
    ///
    /// @param dimension the statistical certainty of the assessment
    /// @throws NullPointerException if the dimension is `null`

    public void converging (
      @NotNull final Dimension dimension
    ) {

      signal (
        CONVERGING,
        dimension
      );

    }

    /// Emits a `DEFECTIVE` sign with the specified dimension.
    ///
    /// Convenience method for reporting that the subject is failing to meet its critical invariants.
    /// Equivalent to calling `signal(Sign.DEFECTIVE, dimension)`.
    ///
    /// @param dimension the statistical certainty of the assessment
    /// @throws NullPointerException if the dimension is `null`

    public void defective (
      @NotNull final Dimension dimension
    ) {

      signal (
        DEFECTIVE,
        dimension
      );

    }

    /// Emits a `DEFUNCT` sign with the specified dimension.
    ///
    /// Convenience method for reporting that the subject is doing no work, having ceased to function in its role.
    /// Equivalent to calling `signal(Sign.DEFUNCT, dimension)`.
    ///
    /// @param dimension the statistical certainty of the assessment
    /// @throws NullPointerException if the dimension is `null`

    public void defunct (
      @NotNull final Dimension dimension
    ) {

      signal (
        DEFUNCT,
        dimension
      );

    }

    /// Emits a `DEGRADED` sign with the specified dimension.
    ///
    /// Convenience method for reporting that the subject is functioning with reduced fidelity or capacity.
    /// Equivalent to calling `signal(Sign.DEGRADED, dimension)`.
    ///
    /// @param dimension the statistical certainty of the assessment
    /// @throws NullPointerException if the dimension is `null`

    public void degraded (
      @NotNull final Dimension dimension
    ) {

      signal (
        DEGRADED,
        dimension
      );

    }

    /// Emits a `DIVERGING` sign with the specified dimension.
    ///
    /// Convenience method for reporting that the subject is trending away from its expected condition.
    /// Equivalent to calling `signal(Sign.DIVERGING, dimension)`.
    ///
    /// @param dimension the statistical certainty of the assessment
    /// @throws NullPointerException if the dimension is `null`

    public void diverging (
      @NotNull final Dimension dimension
    ) {

      signal (
        DIVERGING,
        dimension
      );

    }

    /// Emits an `ERRATIC` sign with the specified dimension.
    ///
    /// Convenience method for reporting that the subject is high in variance and unpredictable.
    /// Equivalent to calling `signal(Sign.ERRATIC, dimension)`.
    ///
    /// @param dimension the statistical certainty of the assessment
    /// @throws NullPointerException if the dimension is `null`

    public void erratic (
      @NotNull final Dimension dimension
    ) {

      signal (
        ERRATIC,
        dimension
      );

    }

    /// Signals an operational condition by composing sign and dimension.
    ///
    /// @param sign      the sign component
    /// @param dimension the dimension component

    @SpecRef ( "6.2" )
    @Override
    public void signal (
      @NotNull final Sign sign,
      @NotNull final Dimension dimension
    ) {

      pipe.emit (
        SIGNALS.get (
          sign,
          dimension
        )
      );

    }

    /// Emits a `STABLE` sign with the specified dimension.
    ///
    /// Convenience method for reporting that the subject is holding within its expected bounds.
    /// Equivalent to calling `signal(Sign.STABLE, dimension)`.
    ///
    /// @param dimension the statistical certainty of the assessment
    /// @throws NullPointerException if the dimension is `null`

    public void stable (
      @NotNull final Dimension dimension
    ) {

      signal (
        STABLE,
        dimension
      );

    }

  }

}
