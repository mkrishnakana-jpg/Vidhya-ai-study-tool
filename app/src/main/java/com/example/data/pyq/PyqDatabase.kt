package com.example.data.pyq

object PyqDatabase {
    val samplePyqs = listOf(
        PyqQuestion(
            id = "jee_adv_2022_phy_1",
            exam = "JEE Advanced",
            year = 2022,
            paperSession = "Paper 1",
            subject = "Physics",
            topic = "Rotational Mechanics & Rolling Motion",
            difficulty = "Advanced",
            questionText = "A thin uniform cylindrical shell of mass M and radius R rolls without slipping down an inclined plane of angle θ with the horizontal. Calculate the linear acceleration of the center of mass of the cylindrical shell.",
            steps = listOf(
                PyqStep(
                    stepNumber = 1,
                    promptTitle = "Step 1: Identify Governing Principle & Concept",
                    questionPrompt = "To calculate the linear acceleration of the rolling shell, what core physical law or force/torque equation should we write first?",
                    expectedKeywords = listOf("torque", "newton", "force", "f = ma", "f=ma", "f_net", "mg sin", "mgsin"),
                    correctExplanation = "✅ Correct! We apply Newton's second law for linear motion down the incline: Mg sin(θ) - f = M a, and rotational motion about COM: τ = f · R = I · α.",
                    mistakeGuides = listOf(
                        MistakeGuide("mv", "Conceptual mistake", "F = mv is momentum, not Newton's second law equation.", "Newton's second law relates force to mass times acceleration (F = ma)."),
                        MistakeGuide("work", "Approach mistake", "While energy conservation can give velocity, torque/force analysis gives direct linear acceleration.", "Write forces parallel to incline: Mg sin(θ) - friction force f.")
                    )
                ),
                PyqStep(
                    stepNumber = 2,
                    promptTitle = "Step 2: Moment of Inertia of Cylindrical Shell",
                    questionPrompt = "What is the Moment of Inertia (I) of a thin uniform cylindrical shell about its central longitudinal axis?",
                    expectedKeywords = listOf("mr^2", "m r^2", "mr2", "m r 2", "mr²", "m r²"),
                    correctExplanation = "✅ Excellent! For a thin cylindrical shell (hoop), all mass is at radius R, so I = M R².",
                    mistakeGuides = listOf(
                        MistakeGuide("1/2", "Formula mistake", "1/2 M R² is for a solid cylinder or disc, not a hollow cylindrical shell.", "For a thin hollow cylinder shell, mass is concentrated on the boundary: I = M R²."),
                        MistakeGuide("2/5", "Formula mistake", "2/5 M R² is for a solid sphere.", "Remember: hollow cylinder = M R².")
                    )
                ),
                PyqStep(
                    stepNumber = 3,
                    promptTitle = "Step 3: Rolling Without Slipping Constraint",
                    questionPrompt = "What mathematical relationship links linear acceleration 'a' and angular acceleration 'α' for pure rolling without slipping?",
                    expectedKeywords = listOf("a = alpha r", "a = alpha * r", "a = α r", "a=alpha*r", "a = α*r", "a = r alpha", "a = r * alpha"),
                    correctExplanation = "✅ Spot on! Pure rolling constraint ensures point of contact is instantaneously at rest, giving a = α · R.",
                    mistakeGuides = listOf(
                        MistakeGuide("v = r", "Variable mistake", "v = ω R relates velocities, but we need accelerations for a and α.", "Differentiate v = ω R with respect to time to get a = α R.")
                    )
                ),
                PyqStep(
                    stepNumber = 4,
                    promptTitle = "Step 4: Final Acceleration Calculation",
                    questionPrompt = "Substitute I = M R² and α = a/R into the torque equation to find the final expression for linear acceleration 'a'.",
                    expectedKeywords = listOf("1/2 g sin", "g sin(θ)/2", "g sin/2", "0.5 g sin", "(g sin)/2", "g/2 sin", "g sin θ / 2", "1/2gsin"),
                    correctExplanation = "✅ Outstanding! f · R = (M R²) (a / R) ⇒ f = M a. Substituting into M g sin(θ) - f = M a gives M g sin(θ) = 2 M a ⇒ a = (g sin θ) / 2.",
                    mistakeGuides = listOf(
                        MistakeGuide("2/3", "Calculation mistake", "2/3 g sin(θ) is for a solid sphere or solid cylinder.", "For thin shell: a = g sin(θ) / (1 + I/MR²) = g sin(θ) / (1 + 1) = g sin(θ) / 2.")
                    )
                )
            ),
            hint1 = "💡 Hint 1: Write two equations: Mg sin(θ) - f = M a for linear motion, and f · R = I α for rotational motion.",
            hint2 = "💡 Hint 2: For a thin cylindrical shell, Moment of Inertia I = M R². For no slipping, α = a / R.",
            hint3 = "💡 Hint 3: Substitute f = I α / R = (M R²)(a/R) / R = M a into Mg sin(θ) - f = M a to get Mg sin(θ) = 2 M a.",
            conceptTested = "Torque-Acceleration Relation in Pure Rolling & Moment of Inertia of Cylindrical Shell",
            standardSolution = """
                1. Linear Motion along incline: M g sin(θ) - f = M a  ---(Eq 1)
                2. Rotational Motion about COM: τ = f · R = I α  ---(Eq 2)
                3. Pure rolling condition: a = α · R ⇒ α = a / R
                4. Moment of inertia of hollow cylindrical shell: I = M R²
                5. From Eq 2: f · R = (M R²)(a / R) ⇒ f = M a
                6. Substitute f into Eq 1: M g sin(θ) - M a = M a ⇒ 2 M a = M g sin(θ)
                7. Acceleration a = (g sin θ) / 2.
            """.trimIndent(),
            shortcutSolution = "⚡ **Shortcut Formula**: a = g sin(θ) / (1 + k²/R²). For thin cylindrical shell, k²/R² = 1, so a = g sin(θ) / (1 + 1) = (g sin θ) / 2.",
            conceptualSolution = "🧠 **Conceptual Insight**: Half the gravitational potential energy converted during rolling goes into translational kinetic energy and half goes into rotational kinetic energy.",
            examOrientedSolution = "🎯 **Exam Strategy**: Memorize k²/R² ratios: Shell = 1, Solid cylinder = 0.5, Solid sphere = 0.4. Plug directly into a = g sin(θ)/(1 + k²/R²).",
            followUpQuestion = FollowUpQuestion(
                question = "What would be the acceleration if the object were a solid cylinder (I = 1/2 M R²) instead of a thin shell?",
                options = listOf("2/3 g sin(θ)", "1/2 g sin(θ)", "3/4 g sin(θ)", "5/7 g sin(θ)"),
                correctIndex = 0,
                explanation = "For solid cylinder, I/MR² = 1/2. Thus a = g sin(θ) / (1 + 1/2) = 2/3 g sin(θ)."
            )
        ),
        PyqQuestion(
            id = "jee_main_2023_math_1",
            exam = "JEE Main",
            year = 2023,
            paperSession = "Session 1",
            subject = "Mathematics",
            topic = "Definite Integration & Properties",
            difficulty = "Moderate",
            questionText = "Evaluate the definite integral: I = ∫₀^π (x · sin(x)) / (1 + cos²(x)) dx.",
            steps = listOf(
                PyqStep(
                    stepNumber = 1,
                    promptTitle = "Step 1: Apply King's Property of Definite Integrals",
                    questionPrompt = "Which property of definite integrals helps eliminate the 'x' factor in the numerator for ∫₀^a f(x) dx?",
                    expectedKeywords = listOf("king", "f(a-x)", "f(a - x)", "a-x", "a - x", "integral property", "int_0^a"),
                    correctExplanation = "✅ Correct! We use King's Property: ∫₀^a f(x) dx = ∫₀^a f(a - x) dx. Here x is replaced by (π - x).",
                    mistakeGuides = listOf(
                        MistakeGuide("parts", "Method choice mistake", "Integration by parts directly with 'x' gets very messy due to 1+cos²(x).", "King's property ∫₀^a f(x)dx = ∫₀^a f(a-x)dx cleanly removes x!")
                    )
                ),
                PyqStep(
                    stepNumber = 2,
                    promptTitle = "Step 2: Add Original and Transformed Integrals",
                    questionPrompt = "After replacing x by (π - x), we get I = ∫₀^π ((π - x) sin(x)) / (1 + cos²(x)) dx. What equation do we obtain when we add I + I?",
                    expectedKeywords = listOf("2i = pi", "2i = π", "2i=", "pi int", "π int", "pi * int"),
                    correctExplanation = "✅ Perfect! Adding both integrals yields: 2I = π ∫₀^π sin(x) / (1 + cos²(x)) dx. The 'x' term cancels out!",
                    mistakeGuides = listOf(
                        MistakeGuide("minus", "Sign mistake", "Note that sin(π - x) = sin(x) and cos(π - x) = -cos(x), so cos²(π - x) = cos²(x).", "The denominator remains 1 + cos²(x).")
                    )
                ),
                PyqStep(
                    stepNumber = 3,
                    promptTitle = "Step 3: Substitution Method",
                    questionPrompt = "To solve ∫ sin(x) / (1 + cos²(x)) dx, what substitution u = ? should we make?",
                    expectedKeywords = listOf("u = cos", "u=cos", "cos(x)", "cosx", "cos x"),
                    correctExplanation = "✅ Spot on! Let u = cos(x), then du = -sin(x) dx.",
                    mistakeGuides = listOf(
                        MistakeGuide("sin", "Substitution mistake", "If u = sin(x), du = cos(x) dx, which does not match the numerator sin(x) dx.", "Let u = cos(x), so du = -sin(x) dx.")
                    )
                ),
                PyqStep(
                    stepNumber = 4,
                    promptTitle = "Step 4: Integration & Limit Evaluation",
                    questionPrompt = "Integrating du / (1 + u²) gives arctan(u). Evaluate 2I = π [ -arctan(u) ] from u=1 to u=-1 to find final value of I.",
                    expectedKeywords = listOf("pi^2/4", "pi^2 / 4", "π²/4", "π² / 4", "pi*pi/4", "3.14^2/4"),
                    correctExplanation = "✅ Brilliant! 2I = π [ -arctan(-1) - (-arctan(1)) ] = π [ π/4 + π/4 ] = π² / 2 ⇒ I = π² / 4.",
                    mistakeGuides = listOf(
                        MistakeGuide("pi^2/2", "Algebra mistake", "Remember 2I = π²/2, so dividing both sides by 2 gives I = π²/4.", "Check the factor of 2 in 2I!")
                    )
                )
            ),
            hint1 = "💡 Hint 1: Use King's Property: replace x with (π - x) in the integral.",
            hint2 = "💡 Hint 2: Add I and transformed I to get 2I = π ∫₀^π sin(x) / (1 + cos²(x)) dx.",
            hint3 = "💡 Hint 3: Substitute u = cos(x). The integral becomes ∫ -du / (1 + u²) = arctan(u).",
            conceptTested = "King's Property of Definite Integrals and Standard arctan Substitution",
            standardSolution = """
                1. Given I = ∫₀^π (x sin x)/(1 + cos² x) dx  ---(1)
                2. Apply King's property x → (π - x):
                   I = ∫₀^π ((π - x) sin(π - x))/(1 + cos²(π - x)) dx
                   I = ∫₀^π ((π - x) sin x)/(1 + cos² x) dx  ---(2)
                3. Add (1) and (2):
                   2I = π ∫₀^π (sin x)/(1 + cos² x) dx
                4. Let u = cos x ⇒ du = -sin x dx.
                   When x=0, u=1. When x=π, u=-1.
                   2I = π ∫₁⁻¹ (-du)/(1 + u²) = π ∫₋₁¹ du/(1 + u²)
                5. 2I = π [arctan u]₋₁¹ = π (π/4 - (-π/4)) = π (π/2) = π²/2.
                6. Therefore I = π² / 4.
            """.trimIndent(),
            shortcutSolution = "⚡ **JEE Shortcut**: Whenever numerator has 'x sin(x)' and denominator is symmetric in cos(x), result is always (π / 2) × ∫₀^π sin(x)/Denom dx.",
            conceptualSolution = "🧠 **Conceptual Insight**: Symmetry of (π - x) about x = π/2 allows converting variable weight x into constant average weight π/2.",
            examOrientedSolution = "🎯 **Exam Strategy**: Memorize standard form ∫₀^π x f(sin x) dx = (π/2) ∫₀^π f(sin x) dx.",
            followUpQuestion = FollowUpQuestion(
                question = "What is the value of ∫₀^π x sin(x) dx?",
                options = listOf("π", "2π", "π / 2", "0"),
                correctIndex = 0,
                explanation = "By King's property 2I = π ∫₀^π sin(x) dx = π [-cos(π) - (-cos(0))] = 2π ⇒ I = π."
            )
        ),
        PyqQuestion(
            id = "upsc_2023_polity_1",
            exam = "UPSC CSE",
            year = 2023,
            paperSession = "Prelims Paper 1",
            subject = "Indian Polity & Governance",
            topic = "Constitution - Article 312 All India Services",
            difficulty = "Hard",
            questionText = "Consider the following statements regarding the creation of All India Services in India under Article 312:\n1. Parliament can create an All India Service only if Rajya Sabha passes a resolution.\n2. Such a resolution in Rajya Sabha must be supported by not less than two-thirds of members present and voting.\nWhich of the above statements is/are correct?",
            options = listOf("1 only", "2 only", "Both 1 and 2", "Neither 1 nor 2"),
            correctOptionIndex = 2,
            steps = listOf(
                PyqStep(
                    stepNumber = 1,
                    promptTitle = "Step 1: Identify Exclusive House Initiative",
                    questionPrompt = "Which House of Parliament has the exclusive power to initiate a resolution for creating new All India Services under Article 312?",
                    expectedKeywords = listOf("rajya sabha", "upper house", "council of states", "rajyasabha"),
                    correctExplanation = "✅ Correct! Under Article 312, only Rajya Sabha can pass a resolution declaring national interest for All India Services.",
                    mistakeGuides = listOf(
                        MistakeGuide("lok sabha", "Conceptual mistake", "Lok Sabha cannot initiate an Article 312 resolution; it is a special federal power of Rajya Sabha.", "Rajya Sabha represents states and protects state cadres in All India Services.")
                    )
                ),
                PyqStep(
                    stepNumber = 2,
                    promptTitle = "Step 2: Required Majority Analysis",
                    questionPrompt = "What specific majority is required in Rajya Sabha to pass this resolution under Article 312?",
                    expectedKeywords = listOf("2/3", "two third", "two-third", "two thirds", "special majority", "2/3rd"),
                    correctExplanation = "✅ Perfect! The resolution must be supported by at least two-thirds (2/3) of members present and voting.",
                    mistakeGuides = listOf(
                        MistakeGuide("simple", "Conceptual mistake", "Simple majority is not sufficient for federal changes under Article 312.", "It requires a special majority of 2/3 members present and voting.")
                    )
                ),
                PyqStep(
                    stepNumber = 3,
                    promptTitle = "Step 3: Option Elimination & Final Verification",
                    questionPrompt = "Since both Statement 1 (Rajya Sabha initiative) and Statement 2 (2/3 majority) are correct, which option should be selected?",
                    expectedKeywords = listOf("both 1 and 2", "both", "option c", "c", "both 1 & 2"),
                    correctExplanation = "✅ Spot on! Both statements are 100% accurate per Article 312 of the Constitution of India.",
                    mistakeGuides = listOf(
                        MistakeGuide("1 only", "Overlooking statement 2", "Statement 2 specifies the exact 2/3 majority requirement given in Article 312.", "Both statements are correct!")
                    )
                )
            ),
            hint1 = "💡 Hint 1: Article 312 gives special federal powers to Rajya Sabha representing states.",
            hint2 = "💡 Hint 2: The resolution requires a special majority: 2/3 members present and voting.",
            hint3 = "💡 Hint 3: Check both statements carefully; neither contains any factual error.",
            conceptTested = "Article 312 & Federal Special Powers of Rajya Sabha",
            standardSolution = """
                1. Article 312 specifies that if Rajya Sabha declares by resolution supported by not less than 2/3 members present and voting that it is necessary in national interest, Parliament may by law create All India Services.
                2. Statement 1 is correct: Initiative lies exclusively with Rajya Sabha.
                3. Statement 2 is correct: Requires 2/3 majority of members present & voting.
                4. Hence, Both 1 and 2 are correct.
            """.trimIndent(),
            shortcutSolution = "⚡ **UPSC Elimination Trick**: Rajya Sabha federal powers under Article 249 (state list) and Article 312 (AIS) both strictly mandate 2/3 present and voting.",
            conceptualSolution = "🧠 **Federal Logic**: Since All India Services officers serve in state cadres, federal balance dictates that the House representing States (Rajya Sabha) must authorize it first.",
            examOrientedSolution = "🎯 **Exam Strategy**: Always highlight numbers in UPSC polity statements (e.g. '2/3rd'). Verify against Constitutional text.",
            followUpQuestion = FollowUpQuestion(
                question = "Which article empowers Rajya Sabha to authorize Parliament to make laws on a State List subject in national interest?",
                options = listOf("Article 249", "Article 312", "Article 356", "Article 368"),
                correctIndex = 0,
                explanation = "Article 249 empowers Rajya Sabha to pass a resolution by 2/3 majority authorizing Parliament to legislate on State List matters."
            )
        ),
        PyqQuestion(
            id = "neet_2023_bio_1",
            exam = "NEET UG",
            year = 2023,
            paperSession = "Code F",
            subject = "Biology",
            topic = "Molecular Basis of Inheritance - DNA Replication",
            difficulty = "Moderate",
            questionText = "During DNA replication, the lagging strand is synthesized discontinuously forming Okazaki fragments. Which enzyme catalyzes the covalent joining of these Okazaki fragments?",
            options = listOf("DNA Ligase", "DNA Polymerase III", "Helicase", "RNA Primase"),
            correctOptionIndex = 0,
            steps = listOf(
                PyqStep(
                    stepNumber = 1,
                    promptTitle = "Step 1: Identify Direction of Synthesis",
                    questionPrompt = "In what 5' to 3' or 3' to 5' direction does DNA Polymerase synthesize new strands?",
                    expectedKeywords = listOf("5' to 3'", "5 to 3", "5'-3'", "5-3", "5 prime to 3 prime"),
                    correctExplanation = "✅ Correct! DNA Polymerase can ONLY synthesize DNA in the 5' to 3' direction.",
                    mistakeGuides = listOf(
                        MistakeGuide("3' to 5'", "Direction mistake", "DNA polymerase cannot add nucleotides to the 5' phosphate end.", "Synthesis ALWAYS proceeds 5' to 3'.")
                    )
                ),
                PyqStep(
                    stepNumber = 2,
                    promptTitle = "Step 2: Identify Discontinuous Lagging Strand Engine",
                    questionPrompt = "Because the replication fork opens away from lagging strand 5'->3' orientation, what short segments are formed?",
                    expectedKeywords = listOf("okazaki", "okazaki fragments", "fragment", "short segments"),
                    correctExplanation = "✅ Perfect! Discontinuous synthesis produces short Okazaki fragments.",
                    mistakeGuides = listOf(
                        MistakeGuide("leading", "Term mistake", "Leading strand is synthesized continuously, not in fragments.", "Fragments on lagging strand are Okazaki fragments.")
                    )
                ),
                PyqStep(
                    stepNumber = 3,
                    promptTitle = "Step 3: Enzyme Responsible for Joining Fragments",
                    questionPrompt = "Which enzyme joins Okazaki fragments by forming phosphodiester bonds between adjacent nucleotides?",
                    expectedKeywords = listOf("dna ligase", "ligase", "ligase enzyme"),
                    correctExplanation = "✅ Outstanding! DNA Ligase acts as molecular glue forming phosphodiester bonds to seal nicks.",
                    mistakeGuides = listOf(
                        MistakeGuide("helicase", "Enzyme mistake", "Helicase unzips hydrogen bonds between base pairs, it does not join fragments.", "DNA Ligase is the sealing/joining enzyme.")
                    )
                )
            ),
            hint1 = "💡 Hint 1: Think of the 'molecular glue' enzyme that seals single-strand nicks.",
            hint2 = "💡 Hint 2: This enzyme forms phosphodiester bonds between 3'-OH and 5'-phosphate ends.",
            hint3 = "💡 Hint 3: DNA Polymerase adds nucleotides, but DNA Ligase connects adjacent fragments.",
            conceptTested = "Role of DNA Ligase in Lagging Strand Replication",
            standardSolution = """
                1. DNA Polymerase synthesizes DNA only in 5' → 3' direction.
                2. On lagging template (3' → 5'), synthesis is discontinuous, creating short Okazaki fragments.
                3. RNA primers are removed and replaced with DNA nucleotides by DNA Polymerase I.
                4. DNA Ligase forms phosphodiester bonds between adjacent 3'-OH and 5'-phosphate ends, creating a continuous strand.
            """.trimIndent(),
            shortcutSolution = "⚡ **NEET Memory Keyword**: Helicase = Unzip, Primase = Primer, Polymerase = Build, Ligase = Glue/Join.",
            conceptualSolution = "🧠 **Biological Necessity**: Without DNA Ligase, replication forks would leave single-strand break nicks, leading to chromosomal fragmentation.",
            examOrientedSolution = "🎯 **Exam Strategy**: Always match enzyme function to chemical bond formed: Ligase = Phosphodiester bond.",
            followUpQuestion = FollowUpQuestion(
                question = "Which enzyme unwinds the double helix at the replication fork by breaking hydrogen bonds?",
                options = listOf("DNA Helicase", "DNA Topoisomerase", "DNA Ligase", "RNA Polymerase"),
                correctIndex = 0,
                explanation = "DNA Helicase unzips/unwinds the double helix by breaking hydrogen bonds between complementary base pairs."
            )
        )
    )

    fun getPyqsByExam(exam: String): List<PyqQuestion> {
        if (exam == "All") return samplePyqs
        return samplePyqs.filter { it.exam.equals(exam, ignoreCase = true) }
    }

    fun getPyqById(id: String): PyqQuestion? {
        return samplePyqs.find { it.id == id }
    }
}
