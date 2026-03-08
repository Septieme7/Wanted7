package com.example.matrixwanted

import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.matrixwanted.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: PersonViewModel
    private lateinit var adapter: PersonAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[PersonViewModel::class.java]

        adapter = PersonAdapter(
            onDeleteClick = { person -> viewModel.delete(person) },
            onItemClick = { person ->
                startActivity(DetailActivity.newIntent(this, person.id))
            }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        viewModel.personList.observe(this) { list ->
            adapter.submitList(list)
        }

        val touchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
        ) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                val from = viewHolder.adapterPosition
                val to = target.adapterPosition
                viewModel.movePerson(from, to)
                return true
            }
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}
        })
        touchHelper.attachToRecyclerView(binding.recyclerView)

        binding.fabAdd.setOnClickListener { showAddDialog() }
        binding.btnSort.setOnClickListener { viewModel.sortAlphabetically() }
        binding.btnTheme.setOnClickListener { toggleTheme() }
        binding.btnJC.setOnClickListener { viewModel.registerJCClick() }

        viewModel.triggerEasterEgg.observe(this) { trigger ->
            if (trigger) {
                EasterEggDialog.show(supportFragmentManager)
                viewModel.resetEasterEggTrigger()
            }
        }
    }

    private fun showAddDialog() {
        val input = EditText(this)
        MaterialAlertDialogBuilder(this)
            .setTitle("Ajouter une cible")
            .setView(input)
            .setPositiveButton("Ajouter") { _, _ ->
                val name = input.text.toString().ifEmpty { "Inconnu" }
                val person = Person(
                    name = name,
                    description = generateRandomLongDescription(name),
                    agency = generateRandomAgencies()
                )
                viewModel.insert(person)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun toggleTheme() {
        val current = AppCompatDelegate.getDefaultNightMode()
        if (current == AppCompatDelegate.MODE_NIGHT_YES) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        }
    }

    private fun generateRandomAgencies(): String {
        val agencies = listOf(
            "FBI", "CIA", "INTERPOL", "MI6", "DGSE", "MOSSAD", "FSB", "KGB (Département S)",
            "ALLIANCE TERRIENNE", "RÉPUBLIQUE DE LA CEINTURE", "CONSEIL DES ANCIENS",
            "S.H.I.E.L.D.", "ORDER 66 ENFORCERS", "SECTION 9", "CYBER-POLICE DE TOKYO",
            "U.N.S.C.", "SYNDICAT DU CRIME GALACTIQUE", "OFFICE DE SÉCURITÉ PLANÉTAIRE"
        )
        return agencies.shuffled().take(Random.nextInt(3, 6)).joinToString(" · ")
    }

    private fun generateRandomLongDescription(name: String): String {
        val starters = listOf(
            "Identifié comme $name, cet individu est l'un des plus dangereux fugitifs du secteur.",
            "$name est suspecté d'avoir orchestré le sabotage des serveurs centraux de la Matrice.",
            "Le dossier de $name mentionne des activités illégales s'étendant sur plusieurs décennies.",
            "On ne sait que peu de choses sur $name, si ce n'est sa capacité à disparaître sans laisser de trace."
        )
        val details = listOf(
            "Ses crimes incluent le piratage de données neuronales et l'altération de la réalité virtuelle.",
            "Il est expert en combat rapproché et utilise souvent des armes expérimentales non répertoriées.",
            "Des témoins rapportent qu'il peut se déplacer à une vitesse défiant les lois de la physique connues.",
            "Il possède une technologie de camouflage optique lui permettant de se fondre dans n'importe quel décor."
        )
        val warnings = listOf(
            "ATTENTION : Cet individu est considéré comme armé et extrêmement imprévisible.",
            "Ne tentez pas d'appréhender $name seul. Contactez immédiatement les autorités compétentes.",
            "Toute information menant à sa capture sera récompensée par une prime de 50 millions de crédits.",
            "L'usage de la force létale est autorisé pour toute rencontre avec ce sujet de haute priorité."
        )
        val flavor = listOf(
            "Dernière localisation connue : les bas-fonds de la méga-cité 12, près du réacteur à fusion.",
            "Signes particuliers : une cicatrice numérique sur l'iris gauche et un tatouage de code binaire.",
            "Fréquente souvent les terminaux de données clandestins de la zone neutre.",
            "Il semble être immunisé contre les protocoles de traçage standard des agents de la Matrice."
        )

        return "${starters.random()} ${details.random()} ${details.shuffled().first()} ${flavor.random()} ${flavor.shuffled().first()} ${warnings.random()}"
    }
}
