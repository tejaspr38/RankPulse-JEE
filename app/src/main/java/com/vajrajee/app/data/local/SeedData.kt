package com.vajrajee.app.data.local

import com.vajrajee.app.data.local.entity.BacklogItemEntity
import com.vajrajee.app.data.local.entity.BlockedAppEntity
import com.vajrajee.app.data.local.entity.QuizQuestionEntity
import com.vajrajee.app.data.local.entity.QuoteEntity
import com.vajrajee.app.data.local.entity.StudySessionEntity
import com.vajrajee.app.domain.model.BacklogStatus
import com.vajrajee.app.domain.model.Priority
import com.vajrajee.app.domain.model.Subject
import com.vajrajee.app.domain.model.TaskType
import java.time.LocalDate

object SeedData {

    fun quotes(): List<QuoteEntity> = listOf(
        QuoteEntity(
            text = "Every distracted minute is a rank gifted to someone who stayed at their desk.",
            author = "Vajra Protocol"
        ),
        QuoteEntity(
            text = "IIT does not test how much you know on good days; it tests how steady you remain on hard problems.",
            author = "RankForge Discipline"
        ),
        QuoteEntity(
            text = "Solve the PYQ until the pattern becomes instinct, not memory.",
            author = "JEE Ranker Notes"
        ),
        QuoteEntity(
            text = "Pain of discipline weighs ounces. Pain of regret on result day weighs tons.",
            author = "Vajra Protocol"
        ),
        QuoteEntity(
            text = "One solved rotational dynamics problem today beats ten motivational videos tonight.",
            author = "Aspirant Log"
        ),
        QuoteEntity(
            text = "Accuracy under negative marking is a habit forged in daily timed drills.",
            author = "CBT Mindset"
        ),
        QuoteEntity(
            text = "Your syllabus is finite. Your excuses are optional.",
            author = "Vajra Protocol"
        )
    )

    fun backlogs(todayEpoch: Long = LocalDate.now().toEpochDay()): List<BacklogItemEntity> = listOf(
        BacklogItemEntity(
            subject = Subject.PHYSICS,
            chapterName = "Rotational Dynamics (Moment of Inertia & Rolling)",
            taskType = TaskType.PYQS,
            priority = Priority.HIGH,
            status = BacklogStatus.PENDING,
            targetEpochDay = todayEpoch,
            estimatedHours = 3.5f
        ),
        BacklogItemEntity(
            subject = Subject.CHEMISTRY,
            chapterName = "Aldehydes, Ketones & Carboxylic Acids",
            taskType = TaskType.DPP_MODULE,
            priority = Priority.HIGH,
            status = BacklogStatus.IN_PROGRESS,
            targetEpochDay = todayEpoch + 1,
            estimatedHours = 2.5f
        ),
        BacklogItemEntity(
            subject = Subject.MATHEMATICS,
            chapterName = "Definite Integration & King's Property",
            taskType = TaskType.PYQS,
            priority = Priority.HIGH,
            status = BacklogStatus.PENDING,
            targetEpochDay = todayEpoch,
            estimatedHours = 4.0f
        ),
        BacklogItemEntity(
            subject = Subject.PHYSICS,
            chapterName = "Electrostatics — Gauss's Law & Dipole",
            taskType = TaskType.LECTURE,
            priority = Priority.MEDIUM,
            status = BacklogStatus.IN_PROGRESS,
            targetEpochDay = todayEpoch + 2,
            estimatedHours = 3.0f
        ),
        BacklogItemEntity(
            subject = Subject.CHEMISTRY,
            chapterName = "Ionic Equilibrium (Buffer & Solubility)",
            taskType = TaskType.DPP_MODULE,
            priority = Priority.MEDIUM,
            status = BacklogStatus.PENDING,
            targetEpochDay = todayEpoch + 3,
            estimatedHours = 2.0f
        ),
        BacklogItemEntity(
            subject = Subject.MATHEMATICS,
            chapterName = "Matrices, Determinants & System of Equations",
            taskType = TaskType.PYQS,
            priority = Priority.LOW,
            status = BacklogStatus.MASTERED,
            targetEpochDay = todayEpoch - 2,
            estimatedHours = 2.5f,
            completedAtMillis = System.currentTimeMillis() - 86_400_000L
        )
    )

    fun defaultBlockedApps(): List<BlockedAppEntity> = listOf(
        BlockedAppEntity("com.google.android.youtube", "YouTube", true),
        BlockedAppEntity("com.instagram.android", "Instagram", true),
        BlockedAppEntity("com.zhiliaoapp.musically", "TikTok", true),
        BlockedAppEntity("com.reddit.frontpage", "Reddit", true),
        BlockedAppEntity("com.twitter.android", "X (Twitter)", true),
        BlockedAppEntity("com.discord", "Discord", false)
    )

    fun starterStudySessions(todayEpoch: Long = LocalDate.now().toEpochDay()): List<StudySessionEntity> {
        val now = System.currentTimeMillis()
        val sessions = mutableListOf<StudySessionEntity>()
        // Today's sessions (4.5 hrs so far)
        sessions += StudySessionEntity(
            subject = Subject.PHYSICS,
            durationMinutes = 100,
            modeName = "Deep 50/10",
            completedAtMillis = now - 7_200_000L,
            epochDay = todayEpoch
        )
        sessions += StudySessionEntity(
            subject = Subject.MATHEMATICS,
            durationMinutes = 110,
            modeName = "Deep 50/10",
            completedAtMillis = now - 3_600_000L,
            epochDay = todayEpoch
        )
        sessions += StudySessionEntity(
            subject = Subject.CHEMISTRY,
            durationMinutes = 60,
            modeName = "Sprint 25/5",
            completedAtMillis = now - 1_800_000L,
            epochDay = todayEpoch
        )

        // Past 45 days of realistic consistency data
        for (offset in 1..45) {
            val day = todayEpoch - offset
            if (offset % 9 == 0) continue // occasional rest/mock analysis day
            val phy = 60 + ((offset * 37) % 120)
            val chem = 45 + ((offset * 23) % 90)
            val math = 75 + ((offset * 41) % 130)
            val dayMillis = now - offset * 86_400_000L
                     sessions += StudySessionEntity(
             subject = Subject.PHYSICS,
             durationMinutes = phy,
             modeName = "Deep 50/10",
             completedAtMillis = dayMillis,
             epochDay = day
         )
         sessions += StudySessionEntity(
             subject = Subject.CHEMISTRY,
             durationMinutes = chem,
             modeName = "Sprint 25/5",
             completedAtMillis = dayMillis + 1000,
             epochDay = day
         )
         sessions += StudySessionEntity(
             subject = Subject.MATHEMATICS,
             durationMinutes = math,
             modeName = "Deep 50/10",
             completedAtMillis = dayMillis + 2000,
             epochDay = day
         )
        }
        return sessions
    }

    fun starterQuizQuestions(): List<QuizQuestionEntity> = listOf(
        // PHYSICS (5)
        QuizQuestionEntity(
            subject = Subject.PHYSICS,
            topic = "Rotational Dynamics",
            questionText = "A solid sphere of mass M and radius R rolls without slipping down an inclined plane of angle θ. What is its linear acceleration?",
            optionA = "(5/7) g sinθ",
            optionB = "(2/3) g sinθ",
            optionC = "(1/2) g sinθ",
            optionD = "g sinθ",
            correctOptionIndex = 0,
            explanation = "For rolling without slipping: a = g sinθ / (1 + I / MR²). For a solid sphere, I = (2/5)MR², so a = g sinθ / (1 + 2/5) = (5/7) g sinθ."
        ),
        QuizQuestionEntity(
            subject = Subject.PHYSICS,
            topic = "Electrostatics",
            questionText = "An electric dipole of moment p is placed in a uniform electric field E. What is the work done in rotating it from stable equilibrium (θ = 0°) to unstable equilibrium (θ = 180°)?",
            optionA = "pE",
            optionB = "2pE",
            optionC = "0",
            optionD = "-2pE",
            correctOptionIndex = 1,
            explanation = "Potential energy U(θ) = -pE cosθ. Work done W = U(180°) - U(0°) = (+pE) - (-pE) = 2pE."
        ),
        QuizQuestionEntity(
            subject = Subject.PHYSICS,
            topic = "Current Electricity",
            questionText = "A wire of resistance R is stretched uniformly to double its original length. What is its new resistance?",
            optionA = "2R",
            optionB = "R/2",
            optionC = "4R",
            optionD = "8R",
            correctOptionIndex = 2,
            explanation = "Volume remains constant (A·L = const). When L' = 2L, A' = A/2. Since R = ρL/A, R' = ρ(2L)/(A/2) = 4R."
        ),
        QuizQuestionEntity(
            subject = Subject.PHYSICS,
            topic = "Modern Physics",
            questionText = "In a photoelectric effect experiment, the stopping potential for frequency ν is V₀. If frequency is doubled to 2ν (with work function φ > 0), the new stopping potential is:",
            optionA = "Equal to 2V₀",
            optionB = "Less than 2V₀",
            optionC = "Greater than 2V₀",
            optionD = "V₀ + φ/e",
            correctOptionIndex = 2,
            explanation = "eV₀ = hν - φ. For 2ν: eV₀' = 2hν - φ = 2(eV₀ + φ) - φ = 2eV₀ + φ. Since φ > 0, V₀' > 2V₀."
        ),
        QuizQuestionEntity(
            subject = Subject.PHYSICS,
            topic = "Thermodynamics",
            questionText = "For an ideal monoatomic gas undergoing an adiabatic process, if temperature doubles (T₂ = 2T₁), what is the ratio of final to initial pressure (P₂/P₁)?",
            optionA = "2^(5/2)",
            optionB = "2^(3/2)",
            optionC = "2^(2/5)",
            optionD = "4",
            correctOptionIndex = 0,
            explanation = "In an adiabatic process, P^(1-γ) T^γ = const. For monoatomic gas γ = 5/3, so P ∝ T^(γ/(γ-1)) = T^(5/2). Thus P₂/P₁ = 2^(5/2)."
        ),

        // CHEMISTRY (5)
        QuizQuestionEntity(
            subject = Subject.CHEMISTRY,
            topic = "Chemical Bonding",
            questionText = "According to VSEPR theory, what is the geometry and hybridization of XeF₄?",
            optionA = "Tetrahedral, sp³",
            optionB = "Square planar, sp³d²",
            optionC = "See-saw, sp³d",
            optionD = "Octahedral, sp³d²",
            correctOptionIndex = 1,
            explanation = "Xe has 8 valence e⁻; 4 bond pairs + 2 lone pairs = steric number 6 (sp³d²). With 2 lone pairs opposite each other, molecular geometry is square planar."
        ),
        QuizQuestionEntity(
            subject = Subject.CHEMISTRY,
            topic = "Chemical Kinetics",
            questionText = "For a first-order reaction, the time required for 75% completion is how many times its half-life (t₁/₂)?",
            optionA = "1.5 times",
            optionB = "2 times",
            optionC = "3 times",
            optionD = "4 times",
            correctOptionIndex = 1,
            explanation = "75% completion leaves 25% = (1/2)² of reactant, which takes exactly 2 half-lives (2 × t₁/₂)."
        ),
        QuizQuestionEntity(
            subject = Subject.CHEMISTRY,
            topic = "Organic Chemistry",
            questionText = "Which of the following compounds will NOT give a positive iodoform test (I₂ / NaOH)?",
            optionA = "Ethanol",
            optionB = "Propan-2-one",
            optionC = "Pentan-3-one",
            optionD = "Acetaldehyde",
            correctOptionIndex = 2,
            explanation = "Iodoform test requires a CH₃-C(=O)- or CH₃-CH(OH)- group. Pentan-3-one (CH₃CH₂-CO-CH₂CH₃) lacks a terminal methyl ketone group."
        ),
        QuizQuestionEntity(
            subject = Subject.CHEMISTRY,
            topic = "Coordination Compounds",
            questionText = "What is the spin-only magnetic moment (in BM) of [Fe(CN)₆]⁴⁻?",
            optionA = "0 BM",
            optionB = "4.90 BM",
            optionC = "5.92 BM",
            optionD = "1.73 BM",
            correctOptionIndex = 0,
            explanation = "Fe is in +2 state (d⁶). CN⁻ is a strong-field ligand, causing pairing: t₂g⁶ eg⁰. Zero unpaired electrons → μ = 0 BM."
        ),
        QuizQuestionEntity(
            subject = Subject.CHEMISTRY,
            topic = "Electrochemistry",
            questionText = "At 298 K, if the concentration of Zn²⁺ in a Daniell cell is increased 10-fold while Cu²⁺ is kept constant, the cell EMF:",
            optionA = "Increases by 0.0295 V",
            optionB = "Decreases by 0.0295 V",
            optionC = "Decreases by 0.059 V",
            optionD = "Remains unchanged",
            correctOptionIndex = 1,
            explanation = "E = E° - (0.059/2) log([Zn²⁺]/[Cu²⁺]). Increasing [Zn²⁺] by 10x increases log term by 1, decreasing E by 0.059/2 = 0.0295 V."
        ),

        // MATHEMATICS (5)
        QuizQuestionEntity(
            subject = Subject.MATHEMATICS,
            topic = "Definite Integration",
            questionText = "What is the value of ∫₀^(π/2) [ sin(x) / (sin(x) + cos(x)) ] dx?",
            optionA = "π / 2",
            optionB = "π / 4",
            optionC = "π / 8",
            optionD = "1",
            correctOptionIndex = 1,
            explanation = "Using King's property ∫₀ᵃ f(x)dx = ∫₀ᵃ f(a-x)dx: I + I = ∫₀^(π/2) 1 dx = π/2 ⇒ I = π/4."
        ),
        QuizQuestionEntity(
            subject = Subject.MATHEMATICS,
            topic = "Complex Numbers",
            questionText = "If ω is a non-real cube root of unity, what is the value of (1 + ω - ω²)⁷?",
            optionA = "128 ω",
            optionB = "-128 ω²",
            optionC = "128 ω²",
            optionD = "-128 ω",
            correctOptionIndex = 1,
            explanation = "Since 1 + ω + ω² = 0, 1 + ω = -ω². Thus (-2ω²)⁷ = -128 ω¹⁴ = -128 ω² (since ω³ = 1)."
        ),
        QuizQuestionEntity(
            subject = Subject.MATHEMATICS,
            topic = "Limits",
            questionText = "Evaluate: lim (x → 0) [ (1 - cos 2x) / x² ]",
            optionA = "0",
            optionB = "1",
            optionC = "2",
            optionD = "4",
            correctOptionIndex = 2,
            explanation = "1 - cos 2x = 2 sin²x. So lim (x→0) 2(sin x / x)² = 2(1)² = 2."
        ),
        QuizQuestionEntity(
            subject = Subject.MATHEMATICS,
            topic = "Matrices & Determinants",
            questionText = "If A is a 3×3 matrix such that |A| = 4, what is the value of |2A|?",
            optionA = "8",
            optionB = "16",
            optionC = "32",
            optionD = "64",
            correctOptionIndex = 2,
            explanation = "For an n×n matrix, |kA| = kⁿ|A|. Here n = 3 and k = 2, so |2A| = 2³ × 4 = 8 × 4 = 32."
        ),
        QuizQuestionEntity(
            subject = Subject.MATHEMATICS,
            topic = "Vectors & 3D",
            questionText = "If vectors a and b satisfy |a| = 3, |b| = 4, and |a + b| = 5, what is |a - b|?",
            optionA = "3",
            optionB = "4",
            optionC = "5",
            optionD = "7",
            correctOptionIndex = 2,
            explanation = "Since 3² + 4² = 5², a ⊥ b (a·b = 0). Therefore |a - b| = √(|a|² + |b|² - 2a·b) = √(9 + 16) = 5."
        )
    )
}
