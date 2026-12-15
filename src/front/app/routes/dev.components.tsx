import { useState } from "react";
import { Link } from "react-router";
import {
  ArrowRight,
  CalendarDays,
  CircleCheck,
  ChevronDown,
  Info,
  Plane,
  PlaneTakeoff,
  Search,
  TriangleAlert,
} from "lucide-react";

import {
  LuggageFields,
  type LuggageDraft,
} from "~/components/luggage-fields";

import { toast } from "sonner";

import { Alert, AlertDescription, AlertTitle } from "~/components/ui/alert";
import { Avatar, AvatarFallback } from "~/components/ui/avatar";
import { Badge } from "~/components/ui/badge";
import { Button } from "~/components/ui/button";
import { Calendar } from "~/components/ui/calendar";
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "~/components/ui/card";
import { Checkbox } from "~/components/ui/checkbox";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "~/components/ui/dialog";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuGroup,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "~/components/ui/dropdown-menu";
import { Input } from "~/components/ui/input";
import { Label } from "~/components/ui/label";
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "~/components/ui/popover";
import { RadioGroup, RadioGroupItem } from "~/components/ui/radio-group";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "~/components/ui/select";
import { Separator } from "~/components/ui/separator";
import { Skeleton } from "~/components/ui/skeleton";
import { Toaster } from "~/components/ui/sonner";
import { Switch } from "~/components/ui/switch";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "~/components/ui/table";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "~/components/ui/tabs";
import { formatCOP } from "~/lib/format";
import { Ticket } from "~/components/ui/ticket";
import { Textarea } from "~/components/ui/textarea";
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "~/components/ui/tooltip";

export function clientLoader() {
  // Defense in depth: the route is not registered in production builds.
  if (!import.meta.env.DEV) {
    throw new Response("Not Found", { status: 404 });
  }
  return null;
}

export function meta() {
  return [{ title: "Componentes (dev)" }];
}

const swatches = [
  { name: "Tinta", token: "foreground", hex: "#231F20", cls: "bg-foreground" },
  { name: "Terracota", token: "primary", hex: "#BB4430", cls: "bg-primary" },
  { name: "Turquesa", token: "secondary", hex: "#7EBDC2", cls: "bg-secondary" },
  { name: "Arena", token: "accent", hex: "#F3DFA2", cls: "bg-accent" },
  { name: "Crema (aclarado)", token: "background", hex: "#F8F3EC", cls: "bg-background ring-1 ring-border" },
];

function Section({
  title,
  description,
  children,
}: {
  title: string;
  description?: string;
  children: React.ReactNode;
}) {
  return (
    <section className="flex flex-col gap-5">
      <div>
        <span className="bg-primary mb-3 block h-1.5 w-10 rounded-full" />
        <h2 className="text-2xl font-semibold">{title}</h2>
        {description && (
          <p className="text-muted-foreground mt-1">{description}</p>
        )}
      </div>
      {children}
    </section>
  );
}

const flights = [
  { id: "AV-2041", from: "BOG", to: "MDE", dep: "07:45", arr: "08:50", price: 289900, status: "Confirmado" },
  { id: "AV-1187", from: "MDE", to: "CTG", dep: "13:20", arr: "14:40", price: 214500, status: "Pendiente" },
  { id: "AV-3320", from: "CTG", to: "BOG", dep: "18:05", arr: "19:50", price: 342000, status: "Cancelado" },
];

const statusVariant = {
  Confirmado: "success",
  Pendiente: "warning",
  Cancelado: "destructive",
} as const;

export default function DevComponents() {
  const [date, setDate] = useState<Date | undefined>(new Date());
  const [luggage, setLuggage] = useState<LuggageDraft[]>([]);

  return (
    <TooltipProvider>
      <div className="mx-auto flex max-w-5xl flex-col gap-14 px-6 py-12">
        <header className="flex flex-col gap-4">
          <Badge variant="outline" className="w-fit">
            Solo desarrollo
          </Badge>
          <h1 className="text-5xl font-semibold">Sistema de diseño</h1>
          <p className="text-muted-foreground max-w-xl text-lg">
            Referencia de todos los componentes de interfaz de la aplicación de
            búsqueda de vuelos. Esta página no existe en las compilaciones de
            producción.
          </p>
          <Button variant="ghost" className="w-fit" nativeButton={false} render={<Link to="/" />}>
            Volver al inicio
          </Button>
        </header>

        <Section title="Paleta" description="Tokens semánticos definidos en app.css.">
          <div className="grid grid-cols-2 gap-4 sm:grid-cols-5">
            {swatches.map((s) => (
              <div key={s.name} className="flex flex-col gap-2">
                <div className={`h-20 rounded-2xl ${s.cls}`} />
                <div>
                  <p className="font-medium">{s.name}</p>
                  <p className="text-muted-foreground text-xs">
                    {s.hex} · {s.token}
                  </p>
                </div>
              </div>
            ))}
          </div>
        </Section>

        <Section title="Tipografía">
          <Card>
            <CardContent className="flex flex-col gap-3">
              <h1 className="text-4xl font-semibold">Título 1 · Encuentra tu vuelo</h1>
              <h2 className="text-3xl font-semibold">Título 2 · Resultados de búsqueda</h2>
              <h3 className="text-xl font-semibold">Título 3 · Tus reservas</h3>
              <p>Texto de cuerpo. Compara tarifas, elige tu asiento y gestiona tus viajes en un solo lugar.</p>
              <p className="text-muted-foreground text-sm">Texto atenuado para información secundaria.</p>
            </CardContent>
          </Card>
        </Section>
        <Section
            title="Equipaje"
            description="Validación de maletas para el proceso de compra."
        >
          <LuggageFields
              value={luggage}
              onChange={setLuggage}
          />
        </Section>
        <Section title="Botones">
          <div className="flex flex-wrap items-center gap-3">
            <Button>Reservar vuelo</Button>
            <Button variant="secondary">Secundario</Button>
            <Button variant="accent">Acento</Button>
            <Button variant="dark">Oscuro</Button>
            <Button variant="outline">Contorno</Button>
            <Button variant="ghost">Fantasma</Button>
            <Button variant="destructive">Cancelar reserva</Button>
            <Button variant="link">Enlace</Button>
            <Button disabled>Deshabilitado</Button>
          </div>
          <div className="flex flex-wrap items-center gap-3">
            <Button size="xs">Extra pequeño</Button>
            <Button size="sm">Pequeño</Button>
            <Button>Normal</Button>
            <Button size="lg">
              <Search data-icon="inline-start" />
              Buscar vuelos
            </Button>
            <Button variant="outline">
              Detalles
              <ArrowRight data-icon="inline-end" />
            </Button>
            <Button size="icon" aria-label="Salidas">
              <PlaneTakeoff />
            </Button>
          </div>
        </Section>

        <Section title="Controles de formulario">
          <Card>
            <CardContent className="grid gap-6 sm:grid-cols-2">
              <div className="flex flex-col gap-2">
                <Label htmlFor="from">Origen</Label>
                <Input id="from" placeholder="Bogotá (BOG)" />
              </div>
              <div className="flex flex-col gap-2">
                <Label htmlFor="invalid">Correo (estado inválido)</Label>
                <Input id="invalid" aria-invalid defaultValue="correo-invalido" />
                <p className="text-destructive text-sm">Ingresa un correo electrónico válido.</p>
              </div>
              <div className="flex flex-col gap-2">
                <Label>Clase de cabina</Label>
                <Select
                  defaultValue="economy"
                  items={{ economy: "Económica", premium: "Premium económica", business: "Ejecutiva" }}
                >
                  <SelectTrigger className="w-full">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="economy">Económica</SelectItem>
                    <SelectItem value="premium">Premium económica</SelectItem>
                    <SelectItem value="business">Ejecutiva</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              <div className="flex flex-col gap-2">
                <Label>Fecha de salida</Label>
                <Popover>
                  <PopoverTrigger render={<Button variant="outline" className="justify-start" />}>
                    <CalendarDays data-icon="inline-start" />
                    {date ? date.toLocaleDateString("es-CO") : "Elige una fecha"}
                  </PopoverTrigger>
                  <PopoverContent className="w-auto p-2">
                    <Calendar mode="single" selected={date} onSelect={setDate} />
                  </PopoverContent>
                </Popover>
              </div>
              <div className="flex flex-col gap-2 sm:col-span-2">
                <Label htmlFor="notes">Solicitudes especiales</Label>
                <Textarea id="notes" placeholder="Alimentación, asistencia..." />
              </div>
              <div className="flex flex-col gap-3">
                <Label>Tipo de viaje</Label>
                <RadioGroup defaultValue="return">
                  <div className="flex items-center gap-2">
                    <RadioGroupItem value="return" id="r1" />
                    <Label htmlFor="r1">Ida y vuelta</Label>
                  </div>
                  <div className="flex items-center gap-2">
                    <RadioGroupItem value="oneway" id="r2" />
                    <Label htmlFor="r2">Solo ida</Label>
                  </div>
                </RadioGroup>
              </div>
              <div className="flex flex-col gap-3">
                <Label>Opciones</Label>
                <div className="flex items-center gap-2">
                  <Checkbox id="direct" defaultChecked />
                  <Label htmlFor="direct">Solo vuelos directos</Label>
                </div>
                <div className="flex items-center gap-2">
                  <Switch id="bag" defaultChecked />
                  <Label htmlFor="bag">Incluir equipaje de bodega</Label>
                </div>
              </div>
            </CardContent>
          </Card>
        </Section>

        <Section title="Insignias">
          <div className="flex flex-wrap gap-2">
            <Badge>Normal</Badge>
            <Badge variant="teal">Turquesa</Badge>
            <Badge variant="secondary">Secundario</Badge>
            <Badge variant="success">Confirmado</Badge>
            <Badge variant="warning">Pendiente</Badge>
            <Badge variant="destructive">Cancelado</Badge>
            <Badge variant="outline">Contorno</Badge>
          </div>
        </Section>

        <Section title="Tarjetas" description="Ejemplo: un resultado de búsqueda de vuelo.">
          <div className="grid gap-4 md:grid-cols-2">
            <Card>
              <CardHeader>
                <CardTitle>Bogotá a Medellín</CardTitle>
                <CardDescription>Directo · 1 h 05 min · Económica</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="flex items-center gap-4">
                  <div>
                    <p className="font-heading text-3xl font-semibold">07:45</p>
                    <p className="text-muted-foreground text-sm">BOG</p>
                  </div>
                  <div className="flex flex-1 items-center gap-2">
                    <Separator className="flex-1" />
                    <Plane className="text-primary size-5 rotate-90" />
                    <Separator className="flex-1" />
                  </div>
                  <div className="text-right">
                    <p className="font-heading text-3xl font-semibold">08:50</p>
                    <p className="text-muted-foreground text-sm">MDE</p>
                  </div>
                </div>
              </CardContent>
              <CardFooter className="justify-between">
                <p className="font-heading text-2xl font-semibold">{formatCOP(289900)}</p>
                <Button>Seleccionar</Button>
              </CardFooter>
            </Card>

            <Card className="bg-foreground text-background shadow-[4px_4px_0_var(--primary)]">
              <CardHeader>
                <CardTitle>Superficie oscura</CardTitle>
                <CardDescription className="text-background/70">
                  Úsala para destacados y bloques promocionales.
                </CardDescription>
              </CardHeader>
              <CardContent className="flex items-center gap-3">
                <Avatar>
                  <AvatarFallback className="bg-accent text-accent-foreground">AR</AvatarFallback>
                </Avatar>
                <div>
                  <p className="font-medium">Adrien R.</p>
                  <p className="text-background/70 text-sm">3 viajes próximos</p>
                </div>
              </CardContent>
            </Card>
          </div>
        </Section>

        <Section
          title="Pase de abordar"
          description="Componente de tiquete, usado para los vuelos comprados."
        >
          <div className="flex flex-col gap-6">
            <Ticket
              from={{ code: "BOG", city: "Bogotá", time: "07:45" }}
              to={{ code: "MDE", city: "Medellín", time: "08:50" }}
              flight="AV-2041"
              date="14 mar 2027"
              seat="14A"
              gate="F32"
              price={formatCOP(289900)}
              status={<Badge variant="success">Confirmado</Badge>}
            />
            <Ticket
              from={{ code: "MDE", city: "Medellín", time: "13:20" }}
              to={{ code: "CTG", city: "Cartagena", time: "14:40" }}
              flight="AV-1187"
              date="21 mar 2027"
              seat="7C"
              gate="B12"
              price={formatCOP(214500)}
              status={<Badge variant="warning">Pendiente</Badge>}
            />
            <Ticket
              from={{ code: "BOG", city: "Bogotá", time: "06:00" }}
              to={{ code: "BGA", city: "Bucaramanga", time: "11:00" }}
              via={["MDE", "CLO"]}
              flight="AV-2041 · AV-1187 · AV-3302"
              date="28 mar 2027"
              seat="3A · 11F · 2B"
              gate="A04"
              price={formatCOP(712000)}
              status={<Badge variant="secondary">Programado</Badge>}
            />
          </div>
        </Section>

        <Section title="Tabla" description="Ejemplo: vuelos comprados.">
          <Card className="p-0">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead className="pl-6">Reserva</TableHead>
                  <TableHead>Ruta</TableHead>
                  <TableHead>Horario</TableHead>
                  <TableHead>Estado</TableHead>
                  <TableHead className="pr-6 text-right">Precio</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {flights.map((f) => (
                  <TableRow key={f.id}>
                    <TableCell className="pl-6 font-medium">{f.id}</TableCell>
                    <TableCell>{f.from} a {f.to}</TableCell>
                    <TableCell>{f.dep} - {f.arr}</TableCell>
                    <TableCell>
                      <Badge variant={statusVariant[f.status as keyof typeof statusVariant]}>
                        {f.status}
                      </Badge>
                    </TableCell>
                    <TableCell className="pr-6 text-right">{formatCOP(f.price)}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </Card>
        </Section>

        <Section title="Pestañas">
          <Tabs defaultValue="upcoming">
            <TabsList>
              <TabsTrigger value="upcoming">Próximos</TabsTrigger>
              <TabsTrigger value="past">Pasados</TabsTrigger>
              <TabsTrigger value="cancelled">Cancelado</TabsTrigger>
            </TabsList>
            <TabsContent value="upcoming" className="text-muted-foreground pt-3">
              Aquí aparecen tus próximos vuelos.
            </TabsContent>
            <TabsContent value="past" className="text-muted-foreground pt-3">
              Aquí aparecen tus viajes realizados.
            </TabsContent>
            <TabsContent value="cancelled" className="text-muted-foreground pt-3">
              Aquí aparecen tus reservas canceladas.
            </TabsContent>
          </Tabs>
        </Section>

        <Section title="Alertas y retroalimentación">
          <div className="flex flex-col gap-3">
            <Alert variant="info">
              <Info />
              <AlertTitle>El check-in abre 24 h antes de la salida</AlertTitle>
              <AlertDescription>Recibirás un recordatorio por correo.</AlertDescription>
            </Alert>
            <Alert variant="warning">
              <TriangleAlert />
              <AlertTitle>Las tarifas pueden cambiar</AlertTitle>
              <AlertDescription>El precio queda garantizado una vez completado el pago.</AlertDescription>
            </Alert>
            <Alert variant="success">
              <CircleCheck />
              <AlertTitle>Reserva confirmada</AlertTitle>
              <AlertDescription>Tu tiquete electrónico fue enviado a tu correo.</AlertDescription>
            </Alert>
            <Alert variant="destructive">
              <TriangleAlert />
              <AlertTitle>Pago rechazado</AlertTitle>
              <AlertDescription>Revisa los datos de tu tarjeta e inténtalo de nuevo.</AlertDescription>
            </Alert>
          </div>
          <div className="flex flex-wrap gap-3">
            <Button variant="outline" onClick={() => toast.success("Reserva confirmada", { description: "AV-2041, 14 mar 2027" })}>
              Toast de éxito
            </Button>
            <Button variant="outline" onClick={() => toast.error("Pago rechazado", { description: "Revisa los datos de tu tarjeta." })}>
              Toast de error
            </Button>
            <Button variant="outline" onClick={() => toast.warning("La tarifa está por vencer")}>
              Toast de advertencia
            </Button>
            <Button variant="outline" onClick={() => toast.info("El check-in abre en 24 h")}>
              Toast informativo
            </Button>
            <Button
              variant="outline"
              onClick={() =>
                toast("Asiento 14A seleccionado", {
                  description: "Reservado por 10 minutos.",
                  action: { label: "Deshacer", onClick: () => {} },
                })
              }
            >
              Toast con acción
            </Button>
          </div>
          <div className="flex items-center gap-4">
            <Skeleton className="size-12 rounded-full" />
            <div className="flex flex-col gap-2">
              <Skeleton className="h-4 w-60" />
              <Skeleton className="h-4 w-40" />
            </div>
          </div>
        </Section>

        <Section title="Superpuestos">
          <div className="flex flex-wrap gap-3">
            <Dialog>
              <DialogTrigger render={<Button variant="outline" />}>Abrir diálogo</DialogTrigger>
              <DialogContent>
                <DialogHeader>
                  <DialogTitle>¿Cancelar esta reserva?</DialogTitle>
                  <DialogDescription>
                    El vuelo AV-2041 será cancelado. Las condiciones de reembolso dependen de tu tarifa.
                  </DialogDescription>
                </DialogHeader>
                <DialogFooter>
                  <Button variant="destructive">Cancelar reserva</Button>
                </DialogFooter>
              </DialogContent>
            </Dialog>

            <DropdownMenu>
              <DropdownMenuTrigger render={<Button variant="outline" />}>
                Cuenta
                <ChevronDown data-icon="inline-end" />
              </DropdownMenuTrigger>
              <DropdownMenuContent>
                <DropdownMenuGroup>
                  <DropdownMenuLabel>Mi cuenta</DropdownMenuLabel>
                </DropdownMenuGroup>
                <DropdownMenuSeparator />
                <DropdownMenuItem>Mis vuelos</DropdownMenuItem>
                <DropdownMenuItem>Perfil</DropdownMenuItem>
                <DropdownMenuItem>Cerrar sesión</DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>

            <Tooltip>
              <TooltipTrigger render={<Button variant="ghost" />}>Pasa el cursor</TooltipTrigger>
              <TooltipContent>Contenido del tooltip</TooltipContent>
            </Tooltip>
          </div>
        </Section>
      </div>
      <Toaster />
    </TooltipProvider>
  );
}
