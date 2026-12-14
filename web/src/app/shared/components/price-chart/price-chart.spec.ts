import { TestBed } from '@angular/core/testing';
import * as echarts from 'echarts/core';
import { PriceHistoryPoint } from '../../../core/models/price-history-point.model';
import { PriceChart } from './price-chart';

const chart = vi.hoisted(() => ({ setOption: vi.fn(), resize: vi.fn(), dispose: vi.fn() }));
vi.mock('echarts/core', () => ({ use: vi.fn(), init: vi.fn(() => chart) }));

interface LineSeries {
  data: [string, number][];
  markLine?: { data: { yAxis: number }[] };
}

interface ChartOption {
  series: LineSeries[];
  tooltip: { valueFormatter: (value: number | string) => string };
}

const HISTORY: PriceHistoryPoint[] = [
  { price: 198000, status: 'OK', scrapedAt: '2026-09-01T00:00:00Z' },
  { price: null, status: 'NETWORK_ERROR', scrapedAt: '2026-09-02T00:00:00Z' },
  { price: null, status: 'OK', scrapedAt: '2026-09-03T00:00:00Z' },
  { price: 172500, status: 'OK', scrapedAt: '2026-09-05T00:00:00Z' },
];

async function renderChart(targetPrice: number | null) {
  const fixture = TestBed.createComponent(PriceChart);
  fixture.componentRef.setInput('history', HISTORY);
  fixture.componentRef.setInput('targetPrice', targetPrice);
  await fixture.whenStable();
  return fixture;
}

function lastOption(): ChartOption {
  return chart.setOption.mock.lastCall?.[0] as ChartOption;
}

describe('PriceChart', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('dibuja solo las lecturas correctas con precio', async () => {
    await renderChart(null);

    expect(echarts.init).toHaveBeenCalledOnce();
    expect(lastOption().series[0].data).toEqual([
      ['2026-09-01T00:00:00Z', 198000],
      ['2026-09-05T00:00:00Z', 172500],
    ]);
  });

  it('marca el precio objetivo cuando existe', async () => {
    await renderChart(180000);

    expect(lastOption().series[0].markLine?.data).toEqual([{ yAxis: 180000 }]);
  });

  it('no marca ninguna línea sin precio objetivo', async () => {
    await renderChart(null);

    expect(lastOption().series[0].markLine).toBeUndefined();
  });

  it('formatea los precios del tooltip en pesos', async () => {
    await renderChart(null);

    expect(lastOption().tooltip.valueFormatter(172500)).toBe('$172.500');
  });

  it('redibuja cuando cambia el precio objetivo', async () => {
    const fixture = await renderChart(null);

    fixture.componentRef.setInput('targetPrice', 150000);
    await fixture.whenStable();

    expect(lastOption().series[0].markLine?.data).toEqual([{ yAxis: 150000 }]);
  });

  it('se redimensiona con la ventana', async () => {
    await renderChart(null);

    window.dispatchEvent(new Event('resize'));

    expect(chart.resize).toHaveBeenCalledOnce();
  });

  it('libera el gráfico y deja de escuchar la ventana al destruirse', async () => {
    const fixture = await renderChart(null);

    fixture.destroy();
    window.dispatchEvent(new Event('resize'));

    expect(chart.dispose).toHaveBeenCalledOnce();
    expect(chart.resize).not.toHaveBeenCalled();
  });
});
