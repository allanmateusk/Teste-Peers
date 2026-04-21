import type { DataQuality } from '../types/analysisReport'

interface Props {
  data: DataQuality
}

export function Question6Quality({ data }: Props) {
  const nulosEntries = Object.entries(data.contagemNulosPorCampo ?? {})

  return (
    <>
      <div className="quality-block">
        <h3>Tratamentos aplicados no carregamento / análise</h3>
        {data.resumoTratamentos?.length ? (
          <ul>
            {data.resumoTratamentos.map((t, i) => (
              <li key={i}>{t}</li>
            ))}
          </ul>
        ) : (
          <p className="lead">
            Nenhum registro textual adicional (valores já consistentes ou sem regra de imputação).
          </p>
        )}
      </div>

      <div className="quality-block">
        <h3>Campos com contagem de nulos / vazios (clientes)</h3>
        {nulosEntries.length > 0 ? (
          <div className="table-wrap">
            <table className="data">
              <thead>
                <tr>
                  <th>Campo</th>
                  <th className="num">Ocorrências</th>
                </tr>
              </thead>
              <tbody>
                {nulosEntries.map(([k, v]) => (
                  <tr key={k}>
                    <td>{k}</td>
                    <td className="num">{v}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <p className="lead">Sem contagem de nulos mapeada neste relatório.</p>
        )}
      </div>

      <div className="quality-block">
        <h3>Alertas (valores fora do padrão ou integridade)</h3>
        {data.alertasValoresForaDoPadrao?.length ? (
          <ul>
            {data.alertasValoresForaDoPadrao.map((a, i) => (
              <li key={i}>{a}</li>
            ))}
          </ul>
        ) : (
          <p className="lead">Nenhum alerta levantado pelo verificador automático.</p>
        )}
      </div>
    </>
  )
}
