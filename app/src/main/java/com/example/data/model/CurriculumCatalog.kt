package com.example.data.model

import androidx.compose.ui.graphics.Color

object CurriculumCatalog {
    val subjects: List<SubjectCurriculum> = listOf(
        SubjectCurriculum(
            id = "physics",
            name = "Physics",
            shortTag = "PHY",
            description = "Mechanics, electrostatics, optics & modern physics",
            accentColor = Color(0xFF38BDF8),
            chapters = listOf(
                ChapterDetail(
                    id = "phy_ch1",
                    subjectId = "physics",
                    number = 1,
                    title = "Electric Charges & Fields",
                    summary = "Coulomb's law, electric field lines, dipoles, and Gauss's theorem.",
                    estimatedMinutes = 45,
                    explanation = listOf(
                        "Electric charge is quantized (q = ±ne), conserved in isolated systems, and additive. Like charges repel while opposite charges attract along the line joining them.",
                        "Coulomb's law gives the electrostatic force between two point charges as proportional to the product of charges and inversely proportional to the square of the separation distance.",
                        "Gauss's law links total electric flux through any closed Gaussian surface directly to the net enclosed charge divided by permittivity of free space (ε₀)."
                    ),
                    definitions = listOf(
                        DefinitionItem("Electric Flux (Φ)", "Total number of electric field lines crossing a surface normally: Φ = E · A = EA cos θ."),
                        DefinitionItem("Electric Dipole Moment (p)", "Product of either charge magnitude and separation distance: p = q × 2a, directed from -q to +q."),
                        DefinitionItem("Gaussian Surface", "Any hypothetical closed surface chosen to exploit symmetry when applying Gauss's law.")
                    ),
                    formulas = listOf(
                        FormulaItem("Coulomb's Law", "F = (1 / 4πε₀) · (q₁q₂ / r²)", "k = 9 × 10⁹ N·m²/C²"),
                        FormulaItem("Electric Field", "E = F / q = (1 / 4πε₀) · (q / r²)", "SI unit: N/C or V/m"),
                        FormulaItem("Gauss's Law", "∮ E · dA = q_enclosed / ε₀", "ε₀ = 8.854 × 10⁻¹² C²/N·m²"),
                        FormulaItem("Torque on Dipole", "τ = p × E = pE sin θ", "Maximum at θ = 90°")
                    ),
                    keyNotes = listOf(
                        "Electric field lines never intersect each other and always originate on positive charges.",
                        "Inside a hollow charged spherical conductor, the net electric field is zero (electrostatic shielding).",
                        "Field due to an infinite uniformly charged wire varies as 1/r, while for an infinite plane sheet it is uniform."
                    ),
                    diagram = DiagramSpec(
                        title = "Gauss's Law Concept Map",
                        caption = "Closed spherical surface enclosing +q with radial outward flux",
                        nodes = listOf("Point Charge (+q)", "Radial Field E ∝ 1/r²", "Closed Gaussian Surface", "Net Flux Φ = q / ε₀")
                    ),
                    mcqs = listOf(
                        McqItem(
                            id = "phy1_m1",
                            question = "The SI unit of electric flux is:",
                            options = listOf("N/C", "N·m²/C", "J/C", "C/m²"),
                            correctIndex = 1,
                            explanation = "Φ = E · A, so unit is (N/C) × m² = N·m²/C (equivalently V·m).",
                            topic = "Electric Flux"
                        ),
                        McqItem(
                            id = "phy1_m2",
                            question = "What is the electric field inside a hollow uniformly charged spherical shell?",
                            options = listOf("kq/R²", "kq/r²", "Zero", "Infinite"),
                            correctIndex = 2,
                            explanation = "Since enclosed charge q_enc = 0 for any Gaussian sphere inside the shell, E = 0.",
                            topic = "Gauss's Law"
                        ),
                        McqItem(
                            id = "phy1_m3",
                            question = "Torque on an electric dipole in a uniform electric field is maximum when θ is:",
                            options = listOf("0°", "45°", "90°", "180°"),
                            correctIndex = 2,
                            explanation = "τ = pE sin θ achieves its maximum value pE when sin θ = 1, i.e., θ = 90°.",
                            topic = "Electric Dipole"
                        )
                    ),
                    shortAnswers = listOf(
                        QaItem("Why can two electric field lines never cross each other?", "If they crossed, a single point would have two tangents, implying two directions of electric field at the same point, which is impossible.", 2),
                        QaItem("State two properties of electric charge.", "Electric charge is quantized (q = ne) and strictly conserved in an isolated system.", 2)
                    ),
                    longAnswers = listOf(
                        QaItem("Derive the electric field intensity on the axial line of an electric dipole.", "Consider charges -q at A and +q at B separated by 2a. At distance r from center along the axis: E_+ = kq/(r-a)² and E_- = kq/(r+a)². Net E = E_+ - E_- = 2kpr / (r²-a²)². For r >> a, E = 2kp / r³ directed along p.", 5)
                    )
                ),
                ChapterDetail(
                    id = "phy_ch2",
                    subjectId = "physics",
                    number = 2,
                    title = "Current Electricity",
                    summary = "Ohm's law, drift velocity, Kirchhoff's laws, and Wheatstone bridge.",
                    estimatedMinutes = 40,
                    explanation = listOf(
                        "Electric current is the rate of flow of charge through a cross-section (I = dQ/dt). In metallic conductors, free electrons drift slowly under an electric field.",
                        "Kirchhoff's Current Law (KCL) expresses conservation of charge at a junction, while Kirchhoff's Voltage Law (KVL) expresses conservation of energy around any closed loop."
                    ),
                    definitions = listOf(
                        DefinitionItem("Drift Velocity (v_d)", "Average velocity gained by free electrons opposite to the applied electric field."),
                        DefinitionItem("Resistivity (ρ)", "Intrinsic material property independent of conductor dimensions: R = ρl/A.")
                    ),
                    formulas = listOf(
                        FormulaItem("Drift Current", "I = n · e · A · v_d", "n = free electron density"),
                        FormulaItem("Ohm's Law", "V = I · R", "Vector form: J = σE"),
                        FormulaItem("Power Dissipation", "P = VI = I²R = V²/R", "Unit: Watt (W)"),
                        FormulaItem("Wheatstone Balance", "P / Q = R / S", "Zero galvanometer current")
                    ),
                    keyNotes = listOf(
                        "For metals, resistivity increases with temperature; for semiconductors, it decreases.",
                        "Internal resistance r of a cell relates terminal voltage V = E - Ir during discharge."
                    ),
                    diagram = DiagramSpec(
                        title = "Balanced Wheatstone Bridge",
                        caption = "Four resistors forming a diamond network with galvanometer G",
                        nodes = listOf("Node A (Input)", "Branch P / R", "Center Galvanometer (I_g = 0)", "Branch Q / S → Node B")
                    ),
                    mcqs = listOf(
                        McqItem(
                            id = "phy2_m1",
                            question = "Kirchhoff's junction rule is a consequence of conservation of:",
                            options = listOf("Energy", "Charge", "Momentum", "Mass"),
                            correctIndex = 1,
                            explanation = "Sum of currents entering a junction equals sum leaving because charge cannot accumulate.",
                            topic = "Kirchhoff's Laws"
                        ),
                        McqItem(
                            id = "phy2_m2",
                            question = "If the length of a wire is doubled keeping volume constant, its resistance becomes:",
                            options = listOf("Half", "Double", "Four times", "Unchanged"),
                            correctIndex = 2,
                            explanation = "R = ρl/A. Doubling l halves A, so R' = ρ(2l)/(A/2) = 4R.",
                            topic = "Resistivity"
                        )
                    ),
                    shortAnswers = listOf(
                        QaItem("Define mobility of a charge carrier.", "Mobility μ is the magnitude of drift velocity per unit electric field: μ = v_d / E.", 2)
                    ),
                    longAnswers = listOf(
                        QaItem("Obtain the balance condition of a Wheatstone bridge using Kirchhoff's laws.", "Apply KVL to loops ABDA and BCDB with I_g = 0. From loop ABDA: I₁P = I₂R. From loop BCDB: I₁Q = I₂S. Dividing both yields P/Q = R/S.", 5)
                    )
                )
            )
        ),
        SubjectCurriculum(
            id = "chemistry",
            name = "Chemistry",
            shortTag = "CHM",
            description = "Atomic structure, organic reactions, solutions & kinetics",
            accentColor = Color(0xFF8B5CF6),
            chapters = listOf(
                ChapterDetail(
                    id = "chm_ch1",
                    subjectId = "chemistry",
                    number = 1,
                    title = "Atomic Structure",
                    summary = "Bohr model, de Broglie wavelength, quantum numbers, and Aufbau rule.",
                    estimatedMinutes = 35,
                    explanation = listOf(
                        "Electrons exhibit wave-particle duality. The Schrödinger wave equation yields atomic orbitals described by four quantum numbers (n, l, m_l, m_s).",
                        "Orbital filling obeys Aufbau principle (increasing n+l), Pauli exclusion principle (no two electrons share all four quantum numbers), and Hund's rule of maximum multiplicity."
                    ),
                    definitions = listOf(
                        DefinitionItem("Heisenberg Principle", "Position and momentum of an electron cannot both be determined simultaneously with exact precision."),
                        DefinitionItem("Orbital", "3D region around the nucleus with high probability (>90%) of finding an electron.")
                    ),
                    formulas = listOf(
                        FormulaItem("de Broglie Relation", "λ = h / (mv) = h / p", "h = 6.626 × 10⁻³⁴ J·s"),
                        FormulaItem("Bohr Energy", "E_n = -13.6 · Z² / n² eV", "Hydrogen atom: Z = 1"),
                        FormulaItem("Uncertainty", "Δx · Δp ≥ h / (4π)", "Quantum limit"),
                        FormulaItem("Photon Energy", "E = hν = hc / λ", "c = 3 × 10⁸ m/s")
                    ),
                    keyNotes = listOf(
                        "Half-filled (d⁵) and completely filled (d¹⁰) subshells have extra exchange energy stability (Cr, Cu).",
                        "Total nodes in an orbital = n - 1 (angular nodes = l, radial nodes = n - l - 1)."
                    ),
                    diagram = DiagramSpec(
                        title = "Quantum Numbers Hierarchy",
                        caption = "Unique address for every electron inside an atom",
                        nodes = listOf("n (Shell / Size)", "l (Subshell / Shape)", "m_l (Orientation)", "m_s (Spin ±1/2)")
                    ),
                    mcqs = listOf(
                        McqItem(
                            id = "chm1_m1",
                            question = "How many radial nodes are present in a 3p orbital?",
                            options = listOf("0", "1", "2", "3"),
                            correctIndex = 1,
                            explanation = "Radial nodes = n - l - 1 = 3 - 1 - 1 = 1.",
                            topic = "Quantum Numbers"
                        ),
                        McqItem(
                            id = "chm1_m2",
                            question = "Which rule states that pairing of electrons does not occur until degenerate orbitals are singly occupied?",
                            options = listOf("Aufbau Principle", "Pauli Principle", "Hund's Rule", "Bohr Postulate"),
                            correctIndex = 2,
                            explanation = "Hund's rule of maximum multiplicity maximizes parallel spins in degenerate orbitals.",
                            topic = "Electron Configuration"
                        )
                    ),
                    shortAnswers = listOf(
                        QaItem("Why is Cr (Z=24) configured as [Ar] 3d⁵ 4s¹ instead of 3d⁴ 4s²?", "A half-filled 3d⁵ subshell provides symmetrical charge distribution and high exchange energy, making it more stable.", 2)
                    ),
                    longAnswers = listOf(
                        QaItem("Explain the four quantum numbers and their physical significance.", "Principal (n): energy shell & size; Azimuthal (l): subshell shape & angular momentum; Magnetic (m_l): spatial orientation (-l to +l); Spin (m_s): intrinsic spin (+1/2 or -1/2).", 5)
                    )
                ),
                ChapterDetail(
                    id = "chm_ch2",
                    subjectId = "chemistry",
                    number = 2,
                    title = "Chemical Kinetics",
                    summary = "Rate laws, order of reaction, integrated equations, and Arrhenius equation.",
                    estimatedMinutes = 40,
                    explanation = listOf(
                        "Chemical kinetics studies how fast reactions proceed and the factors affecting reaction rates: concentration, temperature, surface area, and catalysts.",
                        "For a first-order reaction, half-life (t₁/₂ = 0.693/k) is completely independent of the initial reactant concentration."
                    ),
                    definitions = listOf(
                        DefinitionItem("Order of Reaction", "Sum of powers of concentration terms in the experimentally determined rate law."),
                        DefinitionItem("Activation Energy (E_a)", "Minimum extra energy required by reactant molecules to reach the transition state.")
                    ),
                    formulas = listOf(
                        FormulaItem("First Order Integrated", "k = (2.303 / t) · log([R]₀ / [R])", "Unit of k: s⁻¹"),
                        FormulaItem("First Order Half-life", "t₁/₂ = 0.693 / k", "Independent of [R]₀"),
                        FormulaItem("Arrhenius Equation", "k = A · e^(-E_a / RT)", "Temperature dependence")
                    ),
                    keyNotes = listOf(
                        "Molecularity is always a positive integer and applies only to elementary reactions; order can be zero or fractional.",
                        "Catalysts lower activation energy by providing an alternate pathway without altering ΔG."
                    ),
                    diagram = DiagramSpec(
                        title = "Catalyst Activation Energy Path",
                        caption = "Comparison of catalyzed vs uncatalyzed reaction barrier",
                        nodes = listOf("Reactants", "High E_a Peak (No Catalyst)", "Lower E_a Peak (Catalyzed)", "Products (Same ΔH)")
                    ),
                    mcqs = listOf(
                        McqItem(
                            id = "chm2_m1",
                            question = "The unit of rate constant for a zero-order reaction is:",
                            options = listOf("s⁻¹", "mol L⁻¹ s⁻¹", "L mol⁻¹ s⁻¹", "mol² L⁻² s⁻¹"),
                            correctIndex = 1,
                            explanation = "For zero order, Rate = k, so unit of k matches rate: mol L⁻¹ s⁻¹.",
                            topic = "Rate Laws"
                        )
                    ),
                    shortAnswers = listOf(
                        QaItem("Give two differences between order and molecularity.", "Order is experimental and can be zero/fractional; molecularity is theoretical, applies only to elementary steps, and is always a positive integer.", 2)
                    ),
                    longAnswers = listOf(
                        QaItem("Derive the integrated rate equation for a first-order reaction.", "Start with -d[R]/dt = k[R]. Rearranging gives d[R]/[R] = -k dt. Integrating from [R]₀ at t=0 to [R] at t gives ln([R]₀/[R]) = kt, hence k = (2.303/t) log([R]₀/[R]).", 5)
                    )
                )
            )
        ),
        SubjectCurriculum(
            id = "mathematics",
            name = "Mathematics",
            shortTag = "MTH",
            description = "Calculus, algebra, matrices, vectors & probability",
            accentColor = Color(0xFFA3E635),
            chapters = listOf(
                ChapterDetail(
                    id = "mth_ch1",
                    subjectId = "mathematics",
                    number = 1,
                    title = "Integrals & Calculus",
                    summary = "Indefinite integrals, integration by parts, definite properties & area under curves.",
                    estimatedMinutes = 50,
                    explanation = listOf(
                        "Integration is the inverse process of differentiation. Indefinite integrals include an arbitrary constant C representing a family of antiderivatives.",
                        "Integration by parts follows the ILATE rule (Inverse, Logarithmic, Algebraic, Trigonometric, Exponential) to choose the first function u effectively."
                    ),
                    definitions = listOf(
                        DefinitionItem("Antiderivative", "A function F(x) such that F'(x) = f(x) over the given interval."),
                        DefinitionItem("Definite Integral", "Signed net area bounded by y = f(x), the x-axis, and vertical lines x = a, x = b.")
                    ),
                    formulas = listOf(
                        FormulaItem("Integration by Parts", "∫ u·dv = u·v − ∫ v·du", "Choose u using ILATE"),
                        FormulaItem("King's Property", "∫₀ᵃ f(x)dx = ∫₀ᵃ f(a−x)dx", "Classic JEE/CBSE shortcut"),
                        FormulaItem("Power Rule", "∫ xⁿ dx = xⁿ⁺¹/(n+1) + C", "Valid for n ≠ -1"),
                        FormulaItem("Standard Form", "∫ dx/(x²+a²) = (1/a) tan⁻¹(x/a)+C", "Frequently tested")
                    ),
                    keyNotes = listOf(
                        "If f(-x) = -f(x) (odd function), then ∫₋ₐᵃ f(x)dx = 0 immediately.",
                        "If f(-x) = f(x) (even function), then ∫₋ₐᵃ f(x)dx = 2 ∫₀ᵃ f(x)dx."
                    ),
                    diagram = DiagramSpec(
                        title = "ILATE Priority Order",
                        caption = "Priority guide for choosing 'u' in Integration by Parts",
                        nodes = listOf("I — Inverse Trig", "L — Logarithmic", "A — Algebraic", "T — Trig  •  E — Exp")
                    ),
                    mcqs = listOf(
                        McqItem(
                            id = "mth1_m1",
                            question = "Evaluate ∫₋π/₂^(π/₂) sin³(x) dx:",
                            options = listOf("0", "2", "π", "1/3"),
                            correctIndex = 0,
                            explanation = "sin³(x) is an odd function integrated over a symmetric interval [-a, a], so the result is 0.",
                            topic = "Definite Integrals"
                        ),
                        McqItem(
                            id = "mth1_m2",
                            question = "In ∫ x·ln(x) dx, which function should be chosen as u per ILATE?",
                            options = listOf("x", "ln(x)", "x·ln(x)", "1"),
                            correctIndex = 1,
                            explanation = "Logarithmic (L) precedes Algebraic (A) in ILATE, so u = ln(x) and dv = x dx.",
                            topic = "Integration by Parts"
                        )
                    ),
                    shortAnswers = listOf(
                        QaItem("Evaluate ∫ eˣ (sin x + cos x) dx.", "Using ∫ eˣ[f(x) + f'(x)] dx = eˣf(x) + C with f(x) = sin x, the integral equals eˣ sin x + C.", 2)
                    ),
                    longAnswers = listOf(
                        QaItem("Evaluate ∫₀^(π/2) [√sin x / (√sin x + √cos x)] dx.", "Let I be the integral. Applying King's property replaces x with π/2 - x, swapping sin and cos. Adding both gives 2I = ∫₀^(π/2) 1 dx = π/2, therefore I = π/4.", 5)
                    )
                )
            )
        ),
        SubjectCurriculum(
            id = "biology",
            name = "Biology",
            shortTag = "BIO",
            description = "Genetics, cell biology, photosynthesis & human physiology",
            accentColor = Color(0xFF34D399),
            chapters = listOf(
                ChapterDetail(
                    id = "bio_ch1",
                    subjectId = "biology",
                    number = 1,
                    title = "Photosynthesis",
                    summary = "Light reactions, Calvin cycle, C3 vs C4 pathways, and photorespiration.",
                    estimatedMinutes = 35,
                    explanation = listOf(
                        "Photosynthesis converts light energy into chemical energy inside chloroplasts. Light-dependent reactions occur on thylakoid membranes, generating ATP and NADPH.",
                        "The Calvin cycle (light-independent) takes place in the stroma, fixing atmospheric CO₂ into glucose using the enzyme RuBisCO."
                    ),
                    definitions = listOf(
                        DefinitionItem("RuBisCO", "Most abundant protein on Earth; catalyzes CO₂ fixation in the Calvin cycle."),
                        DefinitionItem("Kranz Anatomy", "Specialized leaf structure in C4 plants minimizing wasteful photorespiration.")
                    ),
                    formulas = listOf(
                        FormulaItem("Overall Reaction", "6CO₂ + 12H₂O → C₆H₁₂O₆ + 6O₂ + 6H₂O", "Requires sunlight & chlorophyll"),
                        FormulaItem("Per Glucose (C3)", "18 ATP + 12 NADPH", "6 turns of Calvin cycle")
                    ),
                    keyNotes = listOf(
                        "O₂ released during photosynthesis comes strictly from photolysis of water (H₂O), not CO₂.",
                        "C4 plants (maize, sugarcane) use PEP carboxylase initially and thrive in hot, bright climates."
                    ),
                    diagram = DiagramSpec(
                        title = "Two-Stage Chloroplast Flow",
                        caption = "Energy transfer from Thylakoid membrane to Stroma",
                        nodes = listOf("Sunlight + H₂O", "Light Reaction (Thylakoid)", "ATP + NADPH", "Calvin Cycle (Stroma) → Glucose")
                    ),
                    mcqs = listOf(
                        McqItem(
                            id = "bio1_m1",
                            question = "The site of the Calvin cycle inside a chloroplast is:",
                            options = listOf("Thylakoid lumen", "Stroma", "Outer membrane", "Grana stack"),
                            correctIndex = 1,
                            explanation = "All enzymes required for carbon fixation reside in the fluid stroma.",
                            topic = "Calvin Cycle"
                        )
                    ),
                    shortAnswers = listOf(
                        QaItem("What is the first stable product of the C3 cycle?", "3-Phosphoglyceric acid (3-PGA), a 3-carbon compound.", 2)
                    ),
                    longAnswers = listOf(
                        QaItem("Contrast C3 and C4 pathways in flowering plants.", "C3 uses RuBisCO in mesophyll cells yielding 3-PGA; suffers photorespiration. C4 uses PEP carboxylase in mesophyll yielding OAA (4C), then transfers malate to bundle-sheath cells exhibiting Kranz anatomy, greatly reducing photorespiration.", 5)
                    )
                )
            )
        ),
        SubjectCurriculum(
            id = "cs",
            name = "Computer Sci",
            shortTag = "CS",
            description = "Python, data structures, SQL databases & networking",
            accentColor = Color(0xFF6366F1),
            chapters = listOf(
                ChapterDetail(
                    id = "cs_ch1",
                    subjectId = "cs",
                    number = 1,
                    title = "Stacks & Queues",
                    summary = "LIFO vs FIFO principles, push/pop operations & real-world applications.",
                    estimatedMinutes = 30,
                    explanation = listOf(
                        "A Stack follows LIFO (Last-In, First-Out) ordering: insertions (push) and deletions (pop) occur at the same end called TOP.",
                        "A Queue follows FIFO (First-In, First-Out) ordering: elements enter at REAR (enqueue) and leave at FRONT (dequeue)."
                    ),
                    definitions = listOf(
                        DefinitionItem("Underflow", "Condition occurring when popping/dequeuing from an empty data structure."),
                        DefinitionItem("Overflow", "Condition occurring when pushing into a fixed-capacity full structure.")
                    ),
                    formulas = listOf(
                        FormulaItem("Push / Pop Time", "O(1)", "Constant time at top"),
                        FormulaItem("Space Complexity", "O(n)", "Proportional to stored items")
                    ),
                    keyNotes = listOf(
                        "Stacks power function call frames, undo/redo editors, and postfix expression evaluation.",
                        "Queues power CPU task scheduling, print spoolers, and breadth-first search (BFS)."
                    ),
                    diagram = DiagramSpec(
                        title = "LIFO vs FIFO Memory",
                        caption = "Comparison of insertion and removal ends",
                        nodes = listOf("Stack: Push/Pop at TOP", "Undo • Call Stack • DFS", "Queue: Enqueue REAR / Dequeue FRONT", "Scheduling • BFS")
                    ),
                    mcqs = listOf(
                        McqItem(
                            id = "cs1_m1",
                            question = "Which data structure is used for recursion call management?",
                            options = listOf("Queue", "Stack", "Graph", "Heap"),
                            correctIndex = 1,
                            explanation = "Each recursive call pushes a frame onto the call stack and pops upon return (LIFO).",
                            topic = "Stacks"
                        )
                    ),
                    shortAnswers = listOf(
                        QaItem("Give two real-world uses of a queue.", "Operating system process scheduling and printer spooling.", 2)
                    ),
                    longAnswers = listOf(
                        QaItem("Explain postfix evaluation using a stack with an example.", "Scan tokens left to right: push operands onto the stack; on encountering an operator, pop top two operands (right then left), compute result, and push back. For '5 3 + 2 *': push 5,3 → pop & add (8) → push 2 → pop & multiply (16).", 5)
                    )
                )
            )
        ),
        SubjectCurriculum(
            id = "english",
            name = "English",
            shortTag = "ENG",
            description = "Comprehension, analytical writing, grammar & literature",
            accentColor = Color(0xFFEC4899),
            chapters = listOf(
                ChapterDetail(
                    id = "eng_ch1",
                    subjectId = "english",
                    number = 1,
                    title = "Formal Writing & Essays",
                    summary = "Structured essays, letters to editors, notice formats & concise rhetoric.",
                    estimatedMinutes = 25,
                    explanation = listOf(
                        "High-scoring CBSE writing pairs clear structural organization (Hook → Thesis → Evidence Paragraphs → Synthesis Conclusion) with crisp formal vocabulary.",
                        "Avoid contractions and slang in formal letters and reports; use cohesive linking words such as 'consequently', 'moreover', and 'nevertheless'."
                    ),
                    definitions = listOf(
                        DefinitionItem("Thesis Statement", "Single clear sentence conveying the central argument or purpose of an essay."),
                        DefinitionItem("Coherence", "Logical flow tying paragraphs and ideas smoothly together.")
                    ),
                    formulas = listOf(
                        FormulaItem("PEEL Paragraph", "Point → Evidence → Explain → Link", "Board-exam body blueprint"),
                        FormulaItem("Formal Letter", "Sender → Date → Receiver → Subject → Body", "Strictly left-aligned")
                    ),
                    keyNotes = listOf(
                        "Keep Notice writing strictly inside a drawn box and within the 50-word limit.",
                        "Active voice delivers sharper clarity in analytical articles."
                    ),
                    diagram = DiagramSpec(
                        title = "PEEL Writing Blueprint",
                        caption = "Paragraph structure for full marks in board exams",
                        nodes = listOf("Point (Claim)", "Evidence (Data/Quote)", "Explain (Analysis)", "Link (Back to Thesis)")
                    ),
                    mcqs = listOf(
                        McqItem(
                            id = "eng1_m1",
                            question = "What is the standard CBSE word limit for a Notice?",
                            options = listOf("50 words", "120 words", "200 words", "300 words"),
                            correctIndex = 0,
                            explanation = "CBSE specifies a crisp 50-word limit enclosed within a box.",
                            topic = "Notice Writing"
                        )
                    ),
                    shortAnswers = listOf(
                        QaItem("Why should the subject line of a formal letter be concise?", "It lets the recipient identify the purpose of the letter immediately at a glance.", 2)
                    ),
                    longAnswers = listOf(
                        QaItem("Outline the structure of an effective analytical article.", "Include a catchy title, byline, opening hook introducing the issue, 2–3 body paragraphs examining causes, impacts, and solutions using PEEL, and a memorable concluding call to action.", 5)
                    )
                )
            )
        )
    )

    fun findSubject(idOrName: String): SubjectCurriculum =
        subjects.firstOrNull {
            it.id.equals(idOrName, ignoreCase = true) || it.name.equals(idOrName, ignoreCase = true)
        } ?: subjects.first()

    fun defaultExamQuestions(subjectName: String): List<ExamQuestion> {
        val subj = findSubject(subjectName)
        val mcqs = subj.chapters.flatMap { it.mcqs }.mapIndexed { idx, m ->
            ExamQuestion(
                id = "def_${subj.id}_$idx",
                question = m.question,
                isSubjective = false,
                options = m.options,
                correctIndex = m.correctIndex,
                topic = m.topic.ifBlank { subj.name },
                rubricOrExplanation = m.explanation,
                marks = 2
            )
        }
        val subjective = subj.chapters.flatMap { it.shortAnswers }.take(2).mapIndexed { idx, qa ->
            ExamQuestion(
                id = "def_sub_${subj.id}_$idx",
                question = qa.question,
                isSubjective = true,
                options = emptyList(),
                correctIndex = -1,
                topic = subj.name,
                rubricOrExplanation = qa.answer,
                marks = qa.marks
            )
        }
        return (mcqs + subjective).take(6)
    }
}
